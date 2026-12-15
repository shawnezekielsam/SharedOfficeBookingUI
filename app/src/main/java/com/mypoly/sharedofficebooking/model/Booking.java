package com.mypoly.sharedofficebooking.model;

public class Booking {
    private final long bookingId;
    private final int roomId;
    private final String roomName;
    private final int roomCapacity;
    private final String bookedForEmail;
    private final String bookedForName;
    private final String createdByEmail;
    private final String bookingDate;
    private final String timeSlot;
    private final BookingStatus status;
    private final String createdAt;

    public Booking(long bookingId, int roomId, String roomName, int roomCapacity,
                   String bookedForEmail, String bookedForName, String createdByEmail,
                   String bookingDate, String timeSlot, BookingStatus status, String createdAt) {
        this.bookingId = bookingId;
        this.roomId = roomId;
        this.roomName = roomName;
        this.roomCapacity = roomCapacity;
        this.bookedForEmail = bookedForEmail;
        this.bookedForName = bookedForName;
        this.createdByEmail = createdByEmail;
        this.bookingDate = bookingDate;
        this.timeSlot = timeSlot;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getBookingId() {
        return bookingId;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public int getRoomCapacity() {
        return roomCapacity;
    }

    public String getBookedForEmail() {
        return bookedForEmail;
    }

    public String getBookedForName() {
        return bookedForName;
    }

    public String getCreatedByEmail() {
        return createdByEmail;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}