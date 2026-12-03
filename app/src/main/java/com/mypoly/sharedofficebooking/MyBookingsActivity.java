package com.mypoly.sharedofficebooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MyBookingsActivity extends AppCompatActivity {

    private View cardBooking1;
    private View cardBooking2;
    private TextView tvNoBookings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        cardBooking1 = findViewById(R.id.cardBooking1);
        cardBooking2 = findViewById(R.id.cardBooking2);
        tvNoBookings = findViewById(R.id.tvNoBookings);

        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnCancelBooking1 = findViewById(R.id.btnCancelBooking1);
        Button btnCancelBooking2 = findViewById(R.id.btnCancelBooking2);
        Button btnViewAvailableRooms = findViewById(R.id.btnViewAvailableRooms);

        btnLogout.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));

        btnCancelBooking1.setOnClickListener(v -> showCancelConfirmationDialog(
                "15 December 2026 [9AM–10AM]",
                "Meeting Room 5",
                "10 Pax",
                "Confirm Cancel Booking",
                cardBooking1
        ));

        btnCancelBooking2.setOnClickListener(v -> showCancelConfirmationDialog(
                "16 December 2026 [3PM–4PM]",
                "Seminar Room 1",
                "35 Pax",
                "Confirm Cancel Request",
                cardBooking2
        ));

        btnViewAvailableRooms.setOnClickListener(v -> {
            Intent intent = new Intent(MyBookingsActivity.this, AvailableRoomsActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void showCancelConfirmationDialog(String dateTime, String roomName, String capacity,
                                              String confirmButtonText, View bookingCard) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_cancel_booking, null);

        TextView tvDialogDateTime = dialogView.findViewById(R.id.tvDialogDateTime);
        TextView tvDialogRoomName = dialogView.findViewById(R.id.tvDialogRoomName);
        TextView tvDialogCapacity = dialogView.findViewById(R.id.tvDialogCapacity);
        Button btnKeepBooking = dialogView.findViewById(R.id.btnKeepBooking);
        Button btnConfirmCancel = dialogView.findViewById(R.id.btnConfirmCancel);

        tvDialogDateTime.setText(dateTime);
        tvDialogRoomName.setText(roomName);
        tvDialogCapacity.setText(capacity);
        btnConfirmCancel.setText(confirmButtonText);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        btnKeepBooking.setOnClickListener(v -> dialog.dismiss());

        btnConfirmCancel.setOnClickListener(v -> {
            bookingCard.setVisibility(View.GONE);
            if (cardBooking1.getVisibility() == View.GONE && cardBooking2.getVisibility() == View.GONE) {
                tvNoBookings.setVisibility(View.VISIBLE);
            }
            Toast.makeText(this, roomName + " booking cancelled", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }
}