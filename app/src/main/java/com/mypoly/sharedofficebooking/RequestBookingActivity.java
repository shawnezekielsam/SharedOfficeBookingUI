package com.mypoly.sharedofficebooking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RequestBookingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_booking);

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnSubmitRequest = findViewById(R.id.btnSubmitRequest);
        TextView tvRoomName = findViewById(R.id.tvRoomName);
        TextView tvRoomCapacity = findViewById(R.id.tvRoomCapacity);
        TextView tvBookingDate = findViewById(R.id.tvBookingDate);
        TextView tvBookingTime = findViewById(R.id.tvBookingTime);

        String roomName = getIntent().getStringExtra("ROOM_NAME");
        String roomCapacity = getIntent().getStringExtra("ROOM_CAPACITY");
        String bookingDate = getIntent().getStringExtra("BOOKING_DATE");
        String bookingTime = getIntent().getStringExtra("BOOKING_TIME");

        if (roomName != null) tvRoomName.setText(roomName);
        if (roomCapacity != null) tvRoomCapacity.setText(roomCapacity);
        if (bookingDate != null) tvBookingDate.setText("Date: " + bookingDate);
        if (bookingTime != null) tvBookingTime.setText("Time: " + bookingTime);

        btnBack.setOnClickListener(v -> finish());

        btnLogout.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));

        btnSubmitRequest.setOnClickListener(v -> {
            Toast.makeText(this, "Booking request submitted (Pending Approval)", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(RequestBookingActivity.this, MyBookingsActivity.class);
            startActivity(intent);
            finish();
        });
    }
}