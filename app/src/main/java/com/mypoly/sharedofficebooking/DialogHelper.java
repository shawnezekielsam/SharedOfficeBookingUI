package com.mypoly.sharedofficebooking;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;

import com.mypoly.sharedofficebooking.auth.SessionManager;
import com.mypoly.sharedofficebooking.data.BookingValidator;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public final class DialogHelper {
    public interface SlotSelectionListener {
        void onSlotSelected(String formattedDate, String timeSlot);
    }

    private DialogHelper() {
    }

    public static void showLogoutConfirmation(Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out of your account?")
                .setNegativeButton("Go Back", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Yes", (dialog, which) -> {
                    new SessionManager(activity).clearSession();
                    Intent intent = new Intent(activity, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    activity.startActivity(intent);
                    activity.finish();
                })
                .show();
    }

    public static void showDateTimePicker(Context context, SlotSelectionListener listener) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    String formattedDate = new SimpleDateFormat("dd MMMM yyyy", Locale.US)
                            .format(selected.getTime());
                    showTimeSlotPicker(context, formattedDate, listener);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePicker.show();
    }

    private static void showTimeSlotPicker(Context context, String formattedDate,
                                           SlotSelectionListener listener) {
        String[] slots = BookingValidator.STANDARD_TIME_SLOTS;
        new AlertDialog.Builder(context)
                .setTitle("Select Time Slot (" + formattedDate + ")")
                .setItems(slots, (dialog, which) -> listener.onSlotSelected(formattedDate, slots[which]))
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static String getTodayFormatted() {
        return new SimpleDateFormat("dd MMMM yyyy", Locale.US)
                .format(Calendar.getInstance().getTime());
    }
}