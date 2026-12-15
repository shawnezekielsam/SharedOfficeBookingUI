package com.mypoly.sharedofficebooking.data;

import com.mypoly.sharedofficebooking.model.Booking;
import com.mypoly.sharedofficebooking.model.BookingStatus;
import com.mypoly.sharedofficebooking.model.Room;

import java.util.List;

public interface BookingDataSource {
    List<Room> getRoomsForSlot(String bookingDate, int startMinute, int endMinute, boolean availableOnly);

    boolean hasOverlappingBooking(int roomId, String bookingDate, int startMinute, int endMinute, long excludeBookingId);

    long insertBooking(int roomId, String bookedForEmail, String bookedForName,
                       String createdByEmail, String bookingDate, String timeSlot,
                       int startMinute, int endMinute, BookingStatus status);

    List<Booking> getBookingsForUser(String userEmail);

    List<Booking> getAllBookings();

    List<Booking> getPendingRequests();

    int getPendingRequestCount();

    Booking getBookingById(long bookingId);

    boolean updateBookingStatus(long bookingId, BookingStatus newStatus);

    boolean deleteBooking(long bookingId);
}