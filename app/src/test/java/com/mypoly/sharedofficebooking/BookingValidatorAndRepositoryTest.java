package com.mypoly.sharedofficebooking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.mypoly.sharedofficebooking.data.BookingDataSource;
import com.mypoly.sharedofficebooking.data.BookingRepository;
import com.mypoly.sharedofficebooking.data.BookingValidator;
import com.mypoly.sharedofficebooking.data.OperationResult;
import com.mypoly.sharedofficebooking.model.Booking;
import com.mypoly.sharedofficebooking.model.BookingStatus;
import com.mypoly.sharedofficebooking.model.Room;
import com.mypoly.sharedofficebooking.model.UserRole;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class BookingValidatorAndRepositoryTest {
    private InMemoryBookingDataSource fakeDataSource;
    private BookingRepository repository;

    @Before
    public void setUp() {
        fakeDataSource = new InMemoryBookingDataSource();
        repository = new BookingRepository(fakeDataSource);
    }

    @Test
    public void parseTimeSlot_validAndInvalidFormats() {
        int[] valid = BookingValidator.parseTimeSlotToMinutes("09:00 - 10:30");
        assertNotNull(valid);
        assertEquals(540, valid[0]);
        assertEquals(630, valid[1]);

        assertNull(BookingValidator.parseTimeSlotToMinutes("14:00 - 13:00"));
        assertNull(BookingValidator.parseTimeSlotToMinutes("10:00 - 10:00"));
        assertNull(BookingValidator.parseTimeSlotToMinutes("invalid-slot"));
    }

    @Test
    public void intervalsOverlap_detectsPartialOverlapAndAllowsAdjacentSlots() {
        assertTrue(BookingValidator.intervalsOverlap(540, 660, 600, 660));
        assertTrue(BookingValidator.intervalsOverlap(540, 600, 570, 630));
        assertFalse(BookingValidator.intervalsOverlap(540, 600, 600, 660));
    }

    @Test
    public void createBooking_blocksOverlappingReservationForSameRoom() {
        OperationResult<Long> first = repository.createBooking(
                1, "james@company.com", "James Lim", "james@company.com",
                "20 December 2026", "09:00 - 11:00", UserRole.MANAGER);
        assertTrue(first.isSuccess());

        OperationResult<Long> overlapping = repository.createBooking(
                1, "samuelraj1234@gmail.com", "Samuel Raj", "samuelraj1234@gmail.com",
                "20 December 2026", "10:00 - 11:00", UserRole.EMPLOYEE);
        assertFalse(overlapping.isSuccess());
        assertTrue(overlapping.getMessage().toLowerCase().contains("overlapping"));
    }

    @Test
    public void getRoomsForRole_hidesBookedRoomsFromEmployeesOnly() {
        repository.createBooking(
                1, "james@company.com", "James Lim", "james@company.com",
                "20 December 2026", "09:00 - 10:00", UserRole.MANAGER);

        OperationResult<List<Room>> employeeView = repository.getRoomsForRole(
                UserRole.EMPLOYEE, "20 December 2026", "09:00 - 10:00");
        OperationResult<List<Room>> managerView = repository.getRoomsForRole(
                UserRole.MANAGER, "20 December 2026", "09:00 - 10:00");

        assertTrue(employeeView.isSuccess());
        assertTrue(managerView.isSuccess());
        assertEquals(6, employeeView.getData().size());
        assertEquals(7, managerView.getData().size());
    }

    @Test
    public void employeeAndManagerApprovalWorkflow_transitionsStatusesCorrectly() {
        OperationResult<Long> request = repository.createBooking(
                3, "samuelraj1234@gmail.com", "Samuel Raj", "samuelraj1234@gmail.com",
                "21 December 2026", "14:00 - 15:00", UserRole.EMPLOYEE);
        assertTrue(request.isSuccess());
        long bookingId = request.getData();
        assertEquals(BookingStatus.PENDING, fakeDataSource.getBookingById(bookingId).getStatus());

        OperationResult<Boolean> unauthorizedReview = repository.reviewRequest(
                bookingId, true, UserRole.EMPLOYEE);
        assertFalse(unauthorizedReview.isSuccess());

        OperationResult<Boolean> approved = repository.reviewRequest(
                bookingId, true, UserRole.MANAGER);
        assertTrue(approved.isSuccess());
        assertEquals(BookingStatus.APPROVED, fakeDataSource.getBookingById(bookingId).getStatus());

        OperationResult<Boolean> employeeCancel = repository.cancelBookingAsEmployee(
                bookingId, "samuelraj1234@gmail.com");
        assertTrue(employeeCancel.isSuccess());
        assertEquals(BookingStatus.CANCEL_REQUESTED, fakeDataSource.getBookingById(bookingId).getStatus());

        OperationResult<Boolean> managerApproveCancel = repository.reviewRequest(
                bookingId, true, UserRole.MANAGER);
        assertTrue(managerApproveCancel.isSuccess());
        assertNull(fakeDataSource.getBookingById(bookingId));
    }

    @Test
    public void roleRestrictions_preventEmployeeFromAccessingManagerQueries() {
        repository.createBooking(
                2, "james@company.com", "James Lim", "james@company.com",
                "22 December 2026", "11:00 - 12:00", UserRole.MANAGER);

        assertTrue(repository.getAllBookings(UserRole.EMPLOYEE).isEmpty());
        assertTrue(repository.getPendingRequests(UserRole.EMPLOYEE).isEmpty());
        assertEquals(0, repository.getPendingRequestCount(UserRole.EMPLOYEE));
        assertFalse(repository.cancelBookingAsManager(1L, UserRole.EMPLOYEE).isSuccess());
    }

    private static final class InMemoryBookingDataSource implements BookingDataSource {
        private static final class StoredBooking {
            long id;
            int roomId;
            String bookedForEmail;
            String bookedForName;
            String createdByEmail;
            String date;
            String timeSlot;
            int startMin;
            int endMin;
            BookingStatus status;
        }

        private final List<Room> rooms = new ArrayList<>();
        private final List<StoredBooking> bookings = new ArrayList<>();
        private long nextId = 1L;

        InMemoryBookingDataSource() {
            rooms.add(new Room(1, "Meeting Room 1", "Meeting", 10, false, "", ""));
            rooms.add(new Room(2, "Meeting Room 2", "Meeting", 12, false, "", ""));
            rooms.add(new Room(3, "Meeting Room 3", "Meeting", 7, false, "", ""));
            rooms.add(new Room(4, "Meeting Room 4", "Meeting", 10, false, "", ""));
            rooms.add(new Room(5, "Meeting Room 5", "Meeting", 10, false, "", ""));
            rooms.add(new Room(6, "Seminar Room 1", "Seminar", 35, false, "", ""));
            rooms.add(new Room(7, "Seminar Room 2", "Seminar", 40, false, "", ""));
        }

        @Override
        public List<Room> getRoomsForSlot(String bookingDate, int startMinute, int endMinute, boolean availableOnly) {
            List<Room> result = new ArrayList<>();
            for (Room base : rooms) {
                StoredBooking conflict = findActiveOverlap(base.getRoomId(), bookingDate, startMinute, endMinute, -1L);
                boolean booked = conflict != null;
                if (availableOnly && booked) {
                    continue;
                }
                result.add(new Room(
                        base.getRoomId(),
                        base.getRoomName(),
                        base.getRoomType(),
                        base.getCapacity(),
                        booked,
                        booked ? conflict.bookedForName : "",
                        booked ? conflict.status.name() : ""
                ));
            }
            return result;
        }

        @Override
        public boolean hasOverlappingBooking(int roomId, String bookingDate, int startMinute,
                                             int endMinute, long excludeBookingId) {
            return findActiveOverlap(roomId, bookingDate, startMinute, endMinute, excludeBookingId) != null;
        }

        @Override
        public long insertBooking(int roomId, String bookedForEmail, String bookedForName,
                                  String createdByEmail, String bookingDate, String timeSlot,
                                  int startMinute, int endMinute, BookingStatus status) {
            StoredBooking sb = new StoredBooking();
            sb.id = nextId++;
            sb.roomId = roomId;
            sb.bookedForEmail = bookedForEmail;
            sb.bookedForName = bookedForName;
            sb.createdByEmail = createdByEmail;
            sb.date = bookingDate;
            sb.timeSlot = timeSlot;
            sb.startMin = startMinute;
            sb.endMin = endMinute;
            sb.status = status;
            bookings.add(sb);
            return sb.id;
        }

        @Override
        public List<Booking> getBookingsForUser(String userEmail) {
            List<Booking> result = new ArrayList<>();
            for (StoredBooking sb : bookings) {
                if (sb.bookedForEmail.equalsIgnoreCase(userEmail)
                        || sb.createdByEmail.equalsIgnoreCase(userEmail)) {
                    result.add(toModel(sb));
                }
            }
            return result;
        }

        @Override
        public List<Booking> getAllBookings() {
            List<Booking> result = new ArrayList<>();
            for (StoredBooking sb : bookings) {
                result.add(toModel(sb));
            }
            return result;
        }

        @Override
        public List<Booking> getPendingRequests() {
            List<Booking> result = new ArrayList<>();
            for (StoredBooking sb : bookings) {
                if (sb.status == BookingStatus.PENDING || sb.status == BookingStatus.CANCEL_REQUESTED) {
                    result.add(toModel(sb));
                }
            }
            return result;
        }

        @Override
        public int getPendingRequestCount() {
            return getPendingRequests().size();
        }

        @Override
        public Booking getBookingById(long bookingId) {
            for (StoredBooking sb : bookings) {
                if (sb.id == bookingId) {
                    return toModel(sb);
                }
            }
            return null;
        }

        @Override
        public boolean updateBookingStatus(long bookingId, BookingStatus newStatus) {
            for (StoredBooking sb : bookings) {
                if (sb.id == bookingId) {
                    sb.status = newStatus;
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean deleteBooking(long bookingId) {
            return bookings.removeIf(sb -> sb.id == bookingId);
        }

        private StoredBooking findActiveOverlap(int roomId, String date, int startMin, int endMin, long excludeId) {
            for (StoredBooking sb : bookings) {
                boolean active = sb.status == BookingStatus.APPROVED
                        || sb.status == BookingStatus.PENDING
                        || sb.status == BookingStatus.CANCEL_REQUESTED;
                if (active && sb.id != excludeId && sb.roomId == roomId && sb.date.equals(date)
                        && BookingValidator.intervalsOverlap(sb.startMin, sb.endMin, startMin, endMin)) {
                    return sb;
                }
            }
            return null;
        }

        private Booking toModel(StoredBooking sb) {
            Room room = rooms.get(sb.roomId - 1);
            return new Booking(sb.id, sb.roomId, room.getRoomName(), room.getCapacity(),
                    sb.bookedForEmail, sb.bookedForName, sb.createdByEmail,
                    sb.date, sb.timeSlot, sb.status, "2026-12-17 00:00:00");
        }
    }
}