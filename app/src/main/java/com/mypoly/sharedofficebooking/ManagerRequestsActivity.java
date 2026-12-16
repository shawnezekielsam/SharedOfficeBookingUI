package com.mypoly.sharedofficebooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mypoly.sharedofficebooking.adapter.RequestAdapter;
import com.mypoly.sharedofficebooking.auth.RoleGuard;
import com.mypoly.sharedofficebooking.data.BookingDatabaseHelper;
import com.mypoly.sharedofficebooking.data.BookingRepository;
import com.mypoly.sharedofficebooking.data.OperationResult;
import com.mypoly.sharedofficebooking.model.Booking;
import com.mypoly.sharedofficebooking.model.UserRole;
import com.mypoly.sharedofficebooking.network.AppExecutors;

import java.util.List;

public class ManagerRequestsActivity extends AppCompatActivity {
    private TextView tvEmptyRequests;
    private RequestAdapter requestAdapter;

    private BookingRepository bookingRepository;
    private AppExecutors executors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.MANAGER)) {
            return;
        }

        setContentView(R.layout.activity_manager_requests);

        bookingRepository = new BookingRepository(BookingDatabaseHelper.getInstance(this));
        executors = AppExecutors.getInstance();

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnLogOut = findViewById(R.id.btnLogOut);
        Button btnViewAllRooms = findViewById(R.id.btnViewAllRooms);
        tvEmptyRequests = findViewById(R.id.tvEmptyRequests);
        RecyclerView rvPendingRequests = findViewById(R.id.rvPendingRequests);

        rvPendingRequests.setLayoutManager(new LinearLayoutManager(this));
        requestAdapter = new RequestAdapter(this::handleReviewDecision);
        rvPendingRequests.setAdapter(requestAdapter);

        btnBack.setOnClickListener(v -> finish());
        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnViewAllRooms.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManagerAllRoomsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        loadPendingRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bookingRepository != null) {
            loadPendingRequests();
        }
    }

    private void loadPendingRequests() {
        executors.diskIO().execute(() -> {
            List<Booking> pending = bookingRepository.getPendingRequests(UserRole.MANAGER);
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                requestAdapter.submitList(pending);
                tvEmptyRequests.setVisibility(pending.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    private void handleReviewDecision(Booking booking, boolean approve) {
        executors.diskIO().execute(() -> {
            OperationResult<Boolean> result = bookingRepository.reviewRequest(
                    booking.getBookingId(), approve, UserRole.MANAGER);
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                loadPendingRequests();
            });
        });
    }
}