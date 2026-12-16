package com.mypoly.sharedofficebooking;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mypoly.sharedofficebooking.adapter.RoomAdapter;
import com.mypoly.sharedofficebooking.auth.RoleGuard;
import com.mypoly.sharedofficebooking.auth.SessionManager;
import com.mypoly.sharedofficebooking.data.BookingDatabaseHelper;
import com.mypoly.sharedofficebooking.data.BookingRepository;
import com.mypoly.sharedofficebooking.data.BookingValidator;
import com.mypoly.sharedofficebooking.data.OperationResult;
import com.mypoly.sharedofficebooking.model.Room;
import com.mypoly.sharedofficebooking.model.UserRole;
import com.mypoly.sharedofficebooking.network.AppExecutors;

import java.util.List;

public class ManagerAllRoomsActivity extends AppCompatActivity {
    private TextView tvSelectedSlotBanner;
    private Button btnManagerRequests;
    private RoomAdapter roomAdapter;

    private SessionManager sessionManager;
    private BookingRepository bookingRepository;
    private AppExecutors executors;

    private String selectedDate;
    private String selectedTimeSlot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.MANAGER)) {
            return;
        }

        setContentView(R.layout.activity_manager_all_rooms);

        sessionManager = new SessionManager(this);
        bookingRepository = new BookingRepository(BookingDatabaseHelper.getInstance(this));
        executors = AppExecutors.getInstance();

        selectedDate = sessionManager.getSelectedDate(DialogHelper.getTodayFormatted());
        selectedTimeSlot = sessionManager.getSelectedTimeSlot(BookingValidator.STANDARD_TIME_SLOTS[0]);

        tvSelectedSlotBanner = findViewById(R.id.tvSelectedSlotBanner);
        View layoutDateTimeSelector = findViewById(R.id.layoutDateTimeSelector);
        Button btnManageStaff = findViewById(R.id.btnManageStaff);
        Button btnLogOut = findViewById(R.id.btnLogOut);
        Button btnManagerBookings = findViewById(R.id.btnManagerBookings);
        btnManagerRequests = findViewById(R.id.btnManagerRequests);
        RecyclerView rvAllRooms = findViewById(R.id.rvAllRooms);

        int spanCount = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 3 : 2;
        rvAllRooms.setLayoutManager(new GridLayoutManager(this, spanCount));
        roomAdapter = new RoomAdapter(true, this::openBookRoomScreen);
        rvAllRooms.setAdapter(roomAdapter);

        layoutDateTimeSelector.setOnClickListener(v ->
                DialogHelper.showDateTimePicker(this, (date, slot) -> {
                    selectedDate = date;
                    selectedTimeSlot = slot;
                    sessionManager.saveSelectedSlot(date, slot);
                    loadAllRoomsAndBadge();
                }));

        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnManageStaff.setOnClickListener(v ->
                startActivity(new Intent(this, ManageStaffActivity.class)));
        btnManagerBookings.setOnClickListener(v ->
                startActivity(new Intent(this, ManagerBookingsActivity.class)));
        btnManagerRequests.setOnClickListener(v ->
                startActivity(new Intent(this, ManagerRequestsActivity.class)));

        loadAllRoomsAndBadge();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bookingRepository != null) {
            loadAllRoomsAndBadge();
        }
    }

    private void loadAllRoomsAndBadge() {
        tvSelectedSlotBanner.setText("Showing all 7 rooms for: " + selectedDate + " [" + selectedTimeSlot + "]");
        executors.diskIO().execute(() -> {
            OperationResult<List<Room>> result = bookingRepository.getRoomsForRole(
                    UserRole.MANAGER, selectedDate, selectedTimeSlot);
            int pendingCount = bookingRepository.getPendingRequestCount(UserRole.MANAGER);

            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (result.isSuccess() && result.getData() != null) {
                    roomAdapter.submitList(result.getData());
                } else {
                    Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                }

                if (pendingCount > 0) {
                    btnManagerRequests.setText("Requests (" + pendingCount + ") •");
                } else {
                    btnManagerRequests.setText("View Requests");
                }
            });
        });
    }

    private void openBookRoomScreen(Room room) {
        Intent intent = new Intent(this, ManagerBookRoomActivity.class);
        intent.putExtra(AvailableRoomsActivity.EXTRA_ROOM_ID, room.getRoomId());
        intent.putExtra(AvailableRoomsActivity.EXTRA_ROOM_NAME, room.getRoomName());
        intent.putExtra(AvailableRoomsActivity.EXTRA_ROOM_CAPACITY, room.getCapacity());
        intent.putExtra(AvailableRoomsActivity.EXTRA_BOOKING_DATE, selectedDate);
        intent.putExtra(AvailableRoomsActivity.EXTRA_TIME_SLOT, selectedTimeSlot);
        startActivity(intent);
    }
}