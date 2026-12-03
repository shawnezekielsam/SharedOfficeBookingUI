package com.mypoly.sharedofficebooking;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AvailableRoomsActivity extends AppCompatActivity {

    private String selectedDate = "15 December 2026";
    private String selectedTime = "9AM–10AM";
    private TextView tvSelectedSlot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_rooms);

        tvSelectedSlot = findViewById(R.id.tvSelectedSlot);
        LinearLayout btnSelectDateTime = findViewById(R.id.btnSelectDateTime);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnBookRoom3 = findViewById(R.id.btnBookRoom3);
        Button btnBookRoom5 = findViewById(R.id.btnBookRoom5);
        Button btnBookSeminar1 = findViewById(R.id.btnBookSeminar1);
        Button btnMyBookings = findViewById(R.id.btnMyBookings);

        btnSelectDateTime.setOnClickListener(v -> showDateAndTimePicker());

        btnLogout.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));

        btnBookRoom3.setOnClickListener(v -> openRequestBooking("Meeting Room 3", "7 Pax"));
        btnBookRoom5.setOnClickListener(v -> openRequestBooking("Meeting Room 5", "10 Pax"));
        btnBookSeminar1.setOnClickListener(v -> openRequestBooking("Seminar Room 1", "35 Pax"));

        btnMyBookings.setOnClickListener(v -> {
            Intent intent = new Intent(AvailableRoomsActivity.this, MyBookingsActivity.class);
            startActivity(intent);
        });
    }

    private void showDateAndTimePicker() {
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        String[] timeSlots = {"9AM–10AM", "10AM–11AM", "11AM–12PM", "2PM–3PM", "3PM–4PM"};

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDate = dayOfMonth + " " + months[month] + " " + year;

            new AlertDialog.Builder(this)
                    .setTitle("Select Time Slot")
                    .setItems(timeSlots, (dialog, which) -> {
                        selectedTime = timeSlots[which];
                        tvSelectedSlot.setText("Showing results for: " + selectedDate + " [" + selectedTime + "]");
                    })
                    .show();
        }, 2026, 11, 15);
        datePicker.show();
    }

    private void openRequestBooking(String roomName, String roomCapacity) {
        Intent intent = new Intent(this, RequestBookingActivity.class);
        intent.putExtra("ROOM_NAME", roomName);
        intent.putExtra("ROOM_CAPACITY", roomCapacity);
        intent.putExtra("BOOKING_DATE", selectedDate);
        intent.putExtra("BOOKING_TIME", selectedTime);
        startActivity(intent);
    }
}