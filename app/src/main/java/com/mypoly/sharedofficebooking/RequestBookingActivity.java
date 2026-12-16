package com.mypoly.sharedofficebooking;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mypoly.sharedofficebooking.auth.RoleGuard;
import com.mypoly.sharedofficebooking.auth.SessionManager;
import com.mypoly.sharedofficebooking.data.BookingDatabaseHelper;
import com.mypoly.sharedofficebooking.data.BookingRepository;
import com.mypoly.sharedofficebooking.data.BookingValidator;
import com.mypoly.sharedofficebooking.data.OperationResult;
import com.mypoly.sharedofficebooking.model.UserRole;
import com.mypoly.sharedofficebooking.network.AppExecutors;

public class RequestBookingActivity extends AppCompatActivity {
    private int roomId;
    private String roomName;
    private int roomCapacity;
    private String bookingDate;
    private String timeSlot;

    private TextView tvStatusCheck;
    private Button btnSubmitRequest;

    private SessionManager sessionManager;
    private BookingDatabaseHelper dbHelper;
    private BookingRepository bookingRepository;
    private AppExecutors executors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.EMPLOYEE)) {
            return;
        }

        setContentView(R.layout.activity_request_booking);

        sessionManager = new SessionManager(this);
        dbHelper = BookingDatabaseHelper.getInstance(this);
        bookingRepository = new BookingRepository(dbHelper);
        executors = AppExecutors.getInstance();

        roomId = getIntent().getIntExtra(AvailableRoomsActivity.EXTRA_ROOM_ID, -1);
        roomName = getIntent().getStringExtra(AvailableRoomsActivity.EXTRA_ROOM_NAME);
        roomCapacity = getIntent().getIntExtra(AvailableRoomsActivity.EXTRA_ROOM_CAPACITY, 0);
        bookingDate = getIntent().getStringExtra(AvailableRoomsActivity.EXTRA_BOOKING_DATE);
        timeSlot = getIntent().getStringExtra(AvailableRoomsActivity.EXTRA_TIME_SLOT);

        if (roomId == -1 || roomName == null || bookingDate == null || timeSlot == null) {
            Toast.makeText(this, "Invalid room selection.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnLogOut = findViewById(R.id.btnLogOut);
        TextView tvRoomName = findViewById(R.id.tvRoomName);
        TextView tvRoomCapacity = findViewById(R.id.tvRoomCapacity);
        TextView tvBookingDate = findViewById(R.id.tvBookingDate);
        TextView tvBookingTime = findViewById(R.id.tvBookingTime);
        tvStatusCheck = findViewById(R.id.tvStatusCheck);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);

        tvRoomName.setText(roomName);
        tvRoomCapacity.setText(roomCapacity + " Pax");
        tvBookingDate.setText("Date: " + bookingDate);
        tvBookingTime.setText("Time: " + timeSlot);

        btnBack.setOnClickListener(v -> finish());
        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnSubmitRequest.setOnClickListener(v -> submitBookingRequest());

        verifySlotAvailability();
    }

    private void verifySlotAvailability() {
        int[] minutes = BookingValidator.parseTimeSlotToMinutes(timeSlot);
        if (minutes == null) {
            tvStatusCheck.setText("Status Check: Invalid time slot.");
            tvStatusCheck.setTextColor(Color.parseColor("#DC2626"));
            btnSubmitRequest.setEnabled(false);
            return;
        }

        executors.diskIO().execute(() -> {
            boolean overlaps = dbHelper.hasOverlappingBooking(roomId, bookingDate, minutes[0], minutes[1], -1L);
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (overlaps) {
                    tvStatusCheck.setText("Status Check: Conflict detected (Overlapping booking exists).");
                    tvStatusCheck.setTextColor(Color.parseColor("#DC2626"));
                    btnSubmitRequest.setEnabled(false);
                } else {
                    tvStatusCheck.setText("Status Check: Time slot is available (No overlapping bookings).");
                    tvStatusCheck.setTextColor(Color.parseColor("#16A34A"));
                    btnSubmitRequest.setEnabled(true);
                }
            });
        });
    }

    private void submitBookingRequest() {
        btnSubmitRequest.setEnabled(false);
        executors.diskIO().execute(() -> {
            OperationResult<Long> result = bookingRepository.createBooking(
                    roomId,
                    sessionManager.getEmail(),
                    sessionManager.getFullName(),
                    sessionManager.getEmail(),
                    bookingDate,
                    timeSlot,
                    UserRole.EMPLOYEE
            );
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                if (result.isSuccess()) {
                    Intent intent = new Intent(this, MyBookingsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    btnSubmitRequest.setEnabled(true);
                    verifySlotAvailability();
                }
            });
        });
    }
}