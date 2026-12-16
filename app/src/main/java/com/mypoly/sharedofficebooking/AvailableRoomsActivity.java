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

public class AvailableRoomsActivity extends AppCompatActivity {
    public static final String EXTRA_ROOM_ID = "extra_room_id";
    public static final String EXTRA_ROOM_NAME = "extra_room_name";
    public static final String EXTRA_ROOM_CAPACITY = "extra_room_capacity";
    public static final String EXTRA_BOOKING_DATE = "extra_booking_date";
    public static final String EXTRA_TIME_SLOT = "extra_time_slot";

    private TextView tvSelectedSlotBanner;
    private TextView tvEmptyRooms;
    private RoomAdapter roomAdapter;

    private SessionManager sessionManager;
    private BookingRepository bookingRepository;
    private AppExecutors executors;

    private String selectedDate;
    private String selectedTimeSlot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.EMPLOYEE)) {
            return;
        }

        setContentView(R.layout.activity_available_rooms);

        sessionManager = new SessionManager(this);
        bookingRepository = new BookingRepository(BookingDatabaseHelper.getInstance(this));
        executors = AppExecutors.getInstance();

        selectedDate = sessionManager.getSelectedDate(DialogHelper.getTodayFormatted());
        selectedTimeSlot = sessionManager.getSelectedTimeSlot(BookingValidator.STANDARD_TIME_SLOTS[0]);

        tvSelectedSlotBanner = findViewById(R.id.tvSelectedSlotBanner);
        tvEmptyRooms = findViewById(R.id.tvEmptyRooms);
        View layoutDateTimeSelector = findViewById(R.id.layoutDateTimeSelector);
        Button btnLogOut = findViewById(R.id.btnLogOut);
        Button btnMyBookings = findViewById(R.id.btnMyBookings);
        RecyclerView rvAvailableRooms = findViewById(R.id.rvAvailableRooms);

        int spanCount = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 3 : 2;
        rvAvailableRooms.setLayoutManager(new GridLayoutManager(this, spanCount));
        roomAdapter = new RoomAdapter(false, this::openRequestBookingScreen);
        rvAvailableRooms.setAdapter(roomAdapter);

        layoutDateTimeSelector.setOnClickListener(v ->
                DialogHelper.showDateTimePicker(this, (date, slot) -> {
                    selectedDate = date;
                    selectedTimeSlot = slot;
                    sessionManager.saveSelectedSlot(date, slot);
                    loadAvailableRooms();
                }));

        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnMyBookings.setOnClickListener(v ->
                startActivity(new Intent(this, MyBookingsActivity.class)));

        loadAvailableRooms();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bookingRepository != null) {
            loadAvailableRooms();
        }
    }

    private void loadAvailableRooms() {
        tvSelectedSlotBanner.setText("Showing results for: " + selectedDate + " [" + selectedTimeSlot + "]");
        executors.diskIO().execute(() -> {
            OperationResult<List<Room>> result = bookingRepository.getRoomsForRole(
                    UserRole.EMPLOYEE, selectedDate, selectedTimeSlot);
            executors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (result.isSuccess() && result.getData() != null) {
                    List<Room> rooms = result.getData();
                    roomAdapter.submitList(rooms);
                    tvEmptyRooms.setVisibility(rooms.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void openRequestBookingScreen(Room room) {
        Intent intent = new Intent(this, RequestBookingActivity.class);
        intent.putExtra(EXTRA_ROOM_ID, room.getRoomId());
        intent.putExtra(EXTRA_ROOM_NAME, room.getRoomName());
        intent.putExtra(EXTRA_ROOM_CAPACITY, room.getCapacity());
        intent.putExtra(EXTRA_BOOKING_DATE, selectedDate);
        intent.putExtra(EXTRA_TIME_SLOT, selectedTimeSlot);
        startActivity(intent);
    }
}