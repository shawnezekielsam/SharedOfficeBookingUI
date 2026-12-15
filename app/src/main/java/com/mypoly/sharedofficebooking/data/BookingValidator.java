package com.mypoly.sharedofficebooking.data;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BookingValidator {
    public static final String[] STANDARD_TIME_SLOTS = {
            "09:00 - 10:00",
            "10:00 - 11:00",
            "11:00 - 12:00",
            "12:00 - 13:00",
            "14:00 - 15:00",
            "15:00 - 16:00",
            "16:00 - 17:00",
            "09:00 - 11:00",
            "14:00 - 16:00"
    };

    private static final Pattern TIME_SLOT_PATTERN =
            Pattern.compile("^(\\d{2}):(\\d{2})\\s*-\\s*(\\d{2}):(\\d{2})$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private BookingValidator() {
    }

    public static int[] parseTimeSlotToMinutes(String timeSlot) {
        if (timeSlot == null) {
            return null;
        }
        Matcher matcher = TIME_SLOT_PATTERN.matcher(timeSlot.trim());
        if (!matcher.matches()) {
            return null;
        }
        int startHour = Integer.parseInt(matcher.group(1));
        int startMin = Integer.parseInt(matcher.group(2));
        int endHour = Integer.parseInt(matcher.group(3));
        int endMin = Integer.parseInt(matcher.group(4));

        if (startHour > 23 || startMin > 59 || endHour > 23 || endMin > 59) {
            return null;
        }
        int startTotal = startHour * 60 + startMin;
        int endTotal = endHour * 60 + endMin;
        if (endTotal <= startTotal) {
            return null;
        }
        return new int[]{startTotal, endTotal};
    }

    public static boolean intervalsOverlap(int startA, int endA, int startB, int endB) {
        return startA < endB && startB < endA;
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidDate(String date) {
        return date != null && !date.trim().isEmpty();
    }
}