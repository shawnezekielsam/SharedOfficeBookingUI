package com.mypoly.sharedofficebooking.data;

import com.mypoly.sharedofficebooking.model.Booking;
import com.mypoly.sharedofficebooking.model.BookingStatus;
import com.mypoly.sharedofficebooking.model.Room;
import com.mypoly.sharedofficebooking.model.UserRole;

import java.util.Collections;
import java.util.List;

public class BookingRepository {
    private final BookingDataSource dataSource;

    public BookingRepository(BookingDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public OperationResult<List<Room>> getRoomsForRole(UserRole role, String bookingDate, String timeSlot) {
        if (!BookingValidator.isValidDate(bookingDate)) {
            return OperationResult.failure("Please select a valid date.");
        }
        int[] minutes = BookingValidator.parseTimeSlotToMinutes(timeSlot);
        if (minutes == null) {
            return OperationResult.failure("Please select a valid time slot.");
        }
        boolean availableOnly = (role == UserRole.EMPLOYEE);
        List<Room> rooms = dataSource.getRoomsForSlot(bookingDate, minutes[0], minutes[1], availableOnly);
        return OperationResult.success(rooms, "Loaded rooms.");
    }

    public OperationResult<Long> createBooking(int roomId, String bookedForEmail, String bookedForName,
                                               String createdByEmail, String bookingDate,
                                               String timeSlot, UserRole actorRole) {
        if (!BookingValidator.isValidDate(bookingDate)) {
            return OperationResult.failure("Booking date is required.");
        }
        int[] minutes = BookingValidator.parseTimeSlotToMinutes(timeSlot);
        if (minutes == null) {
            return OperationResult.failure("Invalid time slot format.");
        }
        if (!BookingValidator.isValidEmail(bookedForEmail)) {
            return OperationResult.failure("A valid staff email address is required.");
        }
        if (bookedForName == null || bookedForName.trim().isEmpty()) {
            return OperationResult.failure("Staff name is required.");
        }

        if (dataSource.hasOverlappingBooking(roomId, bookingDate, minutes[0], minutes[1], -1L)) {
            return OperationResult.failure("This room is already booked or requested for an overlapping time slot.");
        }

        BookingStatus initialStatus = (actorRole == UserRole.MANAGER)
                ? BookingStatus.APPROVED
                : BookingStatus.PENDING;

        long id = dataSource.insertBooking(
                roomId,
                bookedForEmail,
                bookedForName,
                createdByEmail,
                bookingDate,
                timeSlot,
                minutes[0],
                minutes[1],
                initialStatus
        );

        if (id == -1L) {
            return OperationResult.failure("Failed to save booking in local database.");
        }

        String msg = (actorRole == UserRole.MANAGER)
                ? "Booking confirmed."
                : "Booking request submitted (Pending Approval).";
        return OperationResult.success(id, msg);
    }

    public List<Booking> getUserBookings(String userEmail) {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return dataSource.getBookingsForUser(userEmail);
    }

    public List<Booking> getAllBookings(UserRole actorRole) {
        if (actorRole != UserRole.MANAGER) {
            return Collections.emptyList();
        }
        return dataSource.getAllBookings();
    }

    public List<Booking> getPendingRequests(UserRole actorRole) {
        if (actorRole != UserRole.MANAGER) {
            return Collections.emptyList();
        }
        return dataSource.getPendingRequests();
    }

    public int getPendingRequestCount(UserRole actorRole) {
        if (actorRole != UserRole.MANAGER) {
            return 0;
        }
        return dataSource.getPendingRequestCount();
    }

    public OperationResult<Boolean> cancelBookingAsEmployee(long bookingId, String employeeEmail) {
        Booking booking = dataSource.getBookingById(bookingId);
        if (booking == null) {
            return OperationResult.failure("Booking record not found.");
        }
        boolean isOwner = booking.getBookedForEmail().equalsIgnoreCase(employeeEmail)
                || booking.getCreatedByEmail().equalsIgnoreCase(employeeEmail);
        if (!isOwner) {
            return OperationResult.failure("You can only cancel your own bookings.");
        }

        if (booking.getStatus() == BookingStatus.PENDING || booking.getStatus() == BookingStatus.REJECTED) {
            boolean deleted = dataSource.deleteBooking(bookingId);
            return deleted
                    ? OperationResult.success(true, "Booking request removed.")
                    : OperationResult.failure("Could not remove booking request.");
        }

        if (booking.getStatus() == BookingStatus.APPROVED) {
            boolean updated = dataSource.updateBookingStatus(bookingId, BookingStatus.CANCEL_REQUESTED);
            return updated
                    ? OperationResult.success(true, "Cancellation request sent to manager.")
                    : OperationResult.failure("Could not submit cancellation request.");
        }

        return OperationResult.failure("Cancellation is already pending manager review.");
    }

    public OperationResult<Boolean> cancelBookingAsManager(long bookingId, UserRole actorRole) {
        if (actorRole != UserRole.MANAGER) {
            return OperationResult.failure("Only managers can cancel any booking.");
        }
        boolean deleted = dataSource.deleteBooking(bookingId);
        return deleted
                ? OperationResult.success(true, "Booking cancelled and space released.")
                : OperationResult.failure("Failed to cancel booking.");
    }

    public OperationResult<Boolean> reviewRequest(long bookingId, boolean approve, UserRole actorRole) {
        if (actorRole != UserRole.MANAGER) {
            return OperationResult.failure("Only managers can review employee requests.");
        }
        Booking booking = dataSource.getBookingById(bookingId);
        if (booking == null) {
            return OperationResult.failure("Request not found.");
        }

        if (booking.getStatus() == BookingStatus.PENDING) {
            if (approve) {
                int[] minutes = BookingValidator.parseTimeSlotToMinutes(booking.getTimeSlot());
                if (minutes == null) {
                    return OperationResult.failure("Invalid time slot stored on booking.");
                }
                if (dataSource.hasOverlappingBooking(
                        booking.getRoomId(),
                        booking.getBookingDate(),
                        minutes[0],
                        minutes[1],
                        booking.getBookingId())) {
                    return OperationResult.failure("Cannot approve: overlapping booking exists.");
                }
                boolean updated = dataSource.updateBookingStatus(bookingId, BookingStatus.APPROVED);
                return updated
                        ? OperationResult.success(true, "Booking request approved.")
                        : OperationResult.failure("Failed to approve request.");
            } else {
                boolean updated = dataSource.updateBookingStatus(bookingId, BookingStatus.REJECTED);
                return updated
                        ? OperationResult.success(true, "Booking request rejected.")
                        : OperationResult.failure("Failed to reject request.");
            }
        }

        if (booking.getStatus() == BookingStatus.CANCEL_REQUESTED) {
            if (approve) {
                boolean deleted = dataSource.deleteBooking(bookingId);
                return deleted
                        ? OperationResult.success(true, "Cancellation approved; room is now vacant.")
                        : OperationResult.failure("Failed to complete cancellation.");
            } else {
                boolean updated = dataSource.updateBookingStatus(bookingId, BookingStatus.APPROVED);
                return updated
                        ? OperationResult.success(true, "Cancellation rejected; booking remains active.")
                        : OperationResult.failure("Failed to update booking.");
            }
        }

        return OperationResult.failure("This booking is not awaiting review.");
    }
}