package com.mypoly.sharedofficebooking.model;

public enum BookingStatus {
    APPROVED("Approved"),
    PENDING("Pending"),
    CANCEL_REQUESTED("Cancel Requested"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled");

    private final String displayLabel;

    BookingStatus(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    public static BookingStatus fromString(String value) {
        if (value == null) {
            return PENDING;
        }
        try {
            return BookingStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING;
        }
    }
}