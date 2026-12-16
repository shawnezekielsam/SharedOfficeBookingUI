package com.mypoly.sharedofficebooking;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mypoly.sharedofficebooking.adapter.BookingAdapter;
import com.mypoly.sharedofficebooking.auth.RoleGuard;
import com.mypoly.sharedofficebooking.auth.SessionManager;
import com.mypoly.sharedofficebooking.data.BookingDatabaseHelper;
import com.mypoly.sharedofficebooking.data.BookingRepository;
import com.mypoly.sharedofficebooking.data.OperationResult;
import com.mypoly.sharedofficebooking.model.Booking;
import com.mypoly.sharedofficebooking.model.BookingStatus;
import com.mypoly.sharedofficebooking.model.UserRole;
import com.mypoly.sharedofficebooking.network.AppExecutors;

import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {
    private TextView tvEmptyBookings;
    private BookingAdapter bookingAdapter;

    private SessionManager sessionManager;
    private BookingRepository bookingRepository;
    private AppExecutors executors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.EMPLOYEE)) {
            return;
        }

        setContentView(R.layout.activity_my_bookings);

        sessionManager = new SessionManager(this);
        bookingRepository = new BookingRepository(BookingDatabaseHelper.getInstance(this));
        executors = AppExecutors.getInstance();

        Button btnLogOut = findViewById(R.id.btnLogOut);
        Button btnViewAvailableRooms = findViewById(R.id.btnViewAvailableRooms);
        tvEmptyBookings = findViewById(R.id.tvEmptyBookings);
        RecyclerView rvMyBookings = findViewById(R.id.rvMyBookings);

        rvMyBookings.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new BookingAdapter(false, this::showCancelDialog);
        rvMyBookings.setAdapter(bookingAdapter);

        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnViewAvailableRooms.setOnClickListener(v -> {
            Intent intent = new Intent(this, AvailableRoomsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        loadMyBookings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bookingRepository != null) {
            loadMyBookings();
        }
    }

    private void loadMyBookings() {
        String email = sessionManager.getEmail();
        executors.diskIO().execute(() -> {
            List<Booking> bookings = bookingRepository.getUserBookings(email);
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                bookingAdapter.submitList(bookings);
                tvEmptyBookings.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    private void showCancelDialog(Booking booking) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_cancel_booking, null);
        TextView tvCancelSlot = dialogView.findViewById(R.id.tvCancelSlot);
        TextView tvCancelRoomName = dialogView.findViewById(R.id.tvCancelRoomName);
        TextView tvCancelCapacity = dialogView.findViewById(R.id.tvCancelCapacity);
        TextView tvCancelWarning = dialogView.findViewById(R.id.tvCancelWarning);
        Button btnKeepBooking = dialogView.findViewById(R.id.btnKeepBooking);
        Button btnConfirmCancel = dialogView.findViewById(R.id.btnConfirmCancel);

        tvCancelSlot.setText(booking.getBookingDate() + " [" + booking.getTimeSlot() + "]");
        tvCancelRoomName.setText(booking.getRoomName());
        tvCancelCapacity.setText(booking.getRoomCapacity() + " Pax");

        if (booking.getStatus() == BookingStatus.APPROVED) {
            tvCancelWarning.setText("Cancelling an approved booking sends a cancellation request to a manager.");
            btnConfirmCancel.setText("Confirm Cancel Booking");
        } else if (booking.getStatus() == BookingStatus.PENDING) {
            tvCancelWarning.setText("This pending booking request will be removed immediately.");
            btnConfirmCancel.setText("Confirm Cancel Request");
        } else {
            tvCancelWarning.setText("Remove this rejected booking from your list?");
            btnConfirmCancel.setText("Confirm Remove");
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        btnKeepBooking.setOnClickListener(v -> dialog.dismiss());
        btnConfirmCancel.setOnClickListener(v -> {
            dialog.dismiss();
            performCancellation(booking.getBookingId());
        });

        dialog.show();
    }

    private void performCancellation(long bookingId) {
        String email = sessionManager.getEmail();
        executors.diskIO().execute(() -> {
            OperationResult<Boolean> result = bookingRepository.cancelBookingAsEmployee(bookingId, email);
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                if (result.isSuccess()) {
                    loadMyBookings();
                }
            });
        });
    }
}