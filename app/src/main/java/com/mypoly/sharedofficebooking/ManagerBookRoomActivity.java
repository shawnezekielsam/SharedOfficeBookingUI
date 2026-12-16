package com.mypoly.sharedofficebooking;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mypoly.sharedofficebooking.auth.RoleGuard;
import com.mypoly.sharedofficebooking.auth.SessionManager;
import com.mypoly.sharedofficebooking.data.BookingDatabaseHelper;
import com.mypoly.sharedofficebooking.data.BookingRepository;
import com.mypoly.sharedofficebooking.data.BookingValidator;
import com.mypoly.sharedofficebooking.data.OperationResult;
import com.mypoly.sharedofficebooking.model.User;
import com.mypoly.sharedofficebooking.model.UserRole;
import com.mypoly.sharedofficebooking.network.AppExecutors;
import com.mypoly.sharedofficebooking.network.UserRepository;

import java.util.List;

public class ManagerBookRoomActivity extends AppCompatActivity {
    private int roomId;
    private String roomName;
    private int roomCapacity;
    private String bookingDate;
    private String timeSlot;

    private TextView tvStatusCheck;
    private RadioGroup rgBookFor;
    private View layoutOtherUserFields;
    private EditText etOtherStaffEmail;
    private Button btnConfirmBooking;

    private String selectedOtherEmail = "";
    private String selectedOtherName = "";

    private SessionManager sessionManager;
    private BookingDatabaseHelper dbHelper;
    private BookingRepository bookingRepository;
    private UserRepository userRepository;
    private AppExecutors executors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.MANAGER)) {
            return;
        }

        setContentView(R.layout.activity_manager_book_room);

        sessionManager = new SessionManager(this);
        dbHelper = BookingDatabaseHelper.getInstance(this);
        bookingRepository = new BookingRepository(dbHelper);
        userRepository = new UserRepository();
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
        rgBookFor = findViewById(R.id.rgBookFor);
        layoutOtherUserFields = findViewById(R.id.layoutOtherUserFields);
        etOtherStaffEmail = findViewById(R.id.etOtherStaffEmail);
        Button btnPickStaff = findViewById(R.id.btnPickStaff);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        tvRoomName.setText(roomName);
        tvRoomCapacity.setText(roomCapacity + " Pax");
        tvBookingDate.setText("Date: " + bookingDate);
        tvBookingTime.setText("Time: " + timeSlot);

        rgBookFor.setOnCheckedChangeListener((group, checkedId) ->
                layoutOtherUserFields.setVisibility(checkedId == R.id.rbOthers ? View.VISIBLE : View.GONE));

        btnBack.setOnClickListener(v -> finish());
        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnPickStaff.setOnClickListener(v -> openStaffPickerDialog());
        btnConfirmBooking.setOnClickListener(v -> confirmBooking());

        verifySlotAvailability();
    }

    private void verifySlotAvailability() {
        int[] minutes = BookingValidator.parseTimeSlotToMinutes(timeSlot);
        if (minutes == null) {
            tvStatusCheck.setText("Status Check: Invalid time slot.");
            tvStatusCheck.setTextColor(Color.parseColor("#DC2626"));
            btnConfirmBooking.setEnabled(false);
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
                    btnConfirmBooking.setEnabled(false);
                } else {
                    tvStatusCheck.setText("Status Check: Time slot is available (No overlapping bookings).");
                    tvStatusCheck.setTextColor(Color.parseColor("#16A34A"));
                    btnConfirmBooking.setEnabled(true);
                }
            });
        });
    }

    private void openStaffPickerDialog() {
        Toast.makeText(this, "Loading staff directory...", Toast.LENGTH_SHORT).show();
        userRepository.readAllUsers(result -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (!result.isSuccess() || result.getData() == null || result.getData().isEmpty()) {
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            List<User> staffList = result.getData();
            String[] labels = new String[staffList.size()];
            for (int i = 0; i < staffList.size(); i++) {
                User u = staffList.get(i);
                labels[i] = u.getFullName() + " (" + u.getEmail() + ")";
            }

            new AlertDialog.Builder(this)
                    .setTitle("Select Staff Member")
                    .setItems(labels, (dialog, which) -> {
                        User chosen = staffList.get(which);
                        selectedOtherEmail = chosen.getEmail();
                        selectedOtherName = chosen.getFullName();
                        etOtherStaffEmail.setText(chosen.getEmail());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void confirmBooking() {
        boolean bookingForOthers = rgBookFor.getCheckedRadioButtonId() == R.id.rbOthers;
        String targetEmail;
        String targetName;

        if (bookingForOthers) {
            targetEmail = etOtherStaffEmail.getText().toString().trim();
            if (!BookingValidator.isValidEmail(targetEmail)) {
                etOtherStaffEmail.setError("Enter a valid staff email");
                etOtherStaffEmail.requestFocus();
                return;
            }
            if (targetEmail.equalsIgnoreCase(selectedOtherEmail) && !selectedOtherName.isEmpty()) {
                targetName = selectedOtherName;
            } else {
                int atIndex = targetEmail.indexOf('@');
                targetName = atIndex > 0 ? targetEmail.substring(0, atIndex) : targetEmail;
            }
        } else {
            targetEmail = sessionManager.getEmail();
            targetName = sessionManager.getFullName();
        }

        btnConfirmBooking.setEnabled(false);
        executors.diskIO().execute(() -> {
            OperationResult<Long> result = bookingRepository.createBooking(
                    roomId,
                    targetEmail,
                    targetName,
                    sessionManager.getEmail(),
                    bookingDate,
                    timeSlot,
                    UserRole.MANAGER
            );

            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                if (result.isSuccess()) {
                    Intent intent = new Intent(this, ManagerBookingsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    btnConfirmBooking.setEnabled(true);
                    verifySlotAvailability();
                }
            });
        });
    }
}