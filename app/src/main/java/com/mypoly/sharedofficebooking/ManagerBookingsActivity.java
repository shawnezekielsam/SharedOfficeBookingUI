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
import com.mypoly.sharedofficebooking.model.UserRole;
import com.mypoly.sharedofficebooking.network.AppExecutors;

import java.util.List;

public class ManagerBookingsActivity extends AppCompatActivity {
    private TextView tvManagerBookingsTitle;
    private TextView tvEmptyManagerBookings;
    private Button btnOpenRequests;
    private Button btnToggleScope;
    private BookingAdapter bookingAdapter;

    private boolean showAllBookings = false;

    private SessionManager sessionManager;
    private BookingRepository bookingRepository;
    private AppExecutors executors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.MANAGER)) {
            return;
        }

        setContentView(R.layout.activity_manager_bookings);

        sessionManager = new SessionManager(this);
        bookingRepository = new BookingRepository(BookingDatabaseHelper.getInstance(this));
        executors = AppExecutors.getInstance();

        tvManagerBookingsTitle = findViewById(R.id.tvManagerBookingsTitle);
        tvEmptyManagerBookings = findViewById(R.id.tvEmptyManagerBookings);
        btnOpenRequests = findViewById(R.id.btnOpenRequests);
        btnToggleScope = findViewById(R.id.btnToggleScope);
        Button btnViewAllRooms = findViewById(R.id.btnViewAllRooms);
        Button btnLogOut = findViewById(R.id.btnLogOut);
        RecyclerView rvManagerBookings = findViewById(R.id.rvManagerBookings);

        rvManagerBookings.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new BookingAdapter(true, this::showCancelDialog);
        rvManagerBookings.setAdapter(bookingAdapter);

        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnOpenRequests.setOnClickListener(v ->
                startActivity(new Intent(this, ManagerRequestsActivity.class)));

        btnToggleScope.setOnClickListener(v -> {
            showAllBookings = !showAllBookings;
            loadBookings();
        });

        btnViewAllRooms.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManagerAllRoomsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        loadBookings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bookingRepository != null) {
            loadBookings();
        }
    }

    private void loadBookings() {
        tvManagerBookingsTitle.setText(showAllBookings ? "All Bookings" : "My Bookings");
        btnToggleScope.setText(showAllBookings ? "My Bookings" : "All Bookings");

        String email = sessionManager.getEmail();
        executors.diskIO().execute(() -> {
            List<Booking> bookings = showAllBookings
                    ? bookingRepository.getAllBookings(UserRole.MANAGER)
                    : bookingRepository.getUserBookings(email);
            int pendingCount = bookingRepository.getPendingRequestCount(UserRole.MANAGER);

            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                bookingAdapter.submitList(bookings);
                tvEmptyManagerBookings.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
                btnOpenRequests.setText(pendingCount > 0 ? "Requests (" + pendingCount + ") •" : "Requests");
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
        tvCancelWarning.setText("Cancel booking for " + booking.getBookedForName() + " and release this room?");
        btnConfirmCancel.setText("Confirm Cancel Booking");

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        btnKeepBooking.setOnClickListener(v -> dialog.dismiss());
        btnConfirmCancel.setOnClickListener(v -> {
            dialog.dismiss();
            cancelBooking(booking.getBookingId());
        });

        dialog.show();
    }

    private void cancelBooking(long bookingId) {
        executors.diskIO().execute(() -> {
            OperationResult<Boolean> result = bookingRepository.cancelBookingAsManager(
                    bookingId, UserRole.MANAGER);
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                if (result.isSuccess()) {
                    loadBookings();
                }
            });
        });
    }
}