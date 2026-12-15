package com.mypoly.sharedofficebooking.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.mypoly.sharedofficebooking.model.Booking;
import com.mypoly.sharedofficebooking.model.BookingStatus;
import com.mypoly.sharedofficebooking.model.Room;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingDatabaseHelper extends SQLiteOpenHelper implements BookingDataSource {
    private static final String DATABASE_NAME = "shared_office_booking.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_ROOMS = "rooms";
    private static final String COL_ROOM_ID = "room_id";
    private static final String COL_ROOM_NAME = "room_name";
    private static final String COL_ROOM_TYPE = "room_type";
    private static final String COL_CAPACITY = "capacity";

    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COL_BOOKING_ID = "booking_id";
    private static final String COL_BOOKING_ROOM_ID = "room_id";
    private static final String COL_BOOKED_FOR_EMAIL = "booked_for_email";
    private static final String COL_BOOKED_FOR_NAME = "booked_for_name";
    private static final String COL_CREATED_BY_EMAIL = "created_by_email";
    private static final String COL_BOOKING_DATE = "booking_date";
    private static final String COL_TIME_SLOT = "time_slot";
    private static final String COL_START_MINUTE = "start_minute";
    private static final String COL_END_MINUTE = "end_minute";
    private static final String COL_STATUS = "status";
    private static final String COL_CREATED_AT = "created_at";

    private static volatile BookingDatabaseHelper instance;

    private BookingDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static BookingDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (BookingDatabaseHelper.class) {
                if (instance == null) {
                    instance = new BookingDatabaseHelper(context);
                }
            }
        }
        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createRoomsTable = "CREATE TABLE " + TABLE_ROOMS + " ("
                + COL_ROOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ROOM_NAME + " TEXT NOT NULL UNIQUE, "
                + COL_ROOM_TYPE + " TEXT NOT NULL, "
                + COL_CAPACITY + " INTEGER NOT NULL)";

        String createBookingsTable = "CREATE TABLE " + TABLE_BOOKINGS + " ("
                + COL_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_BOOKING_ROOM_ID + " INTEGER NOT NULL, "
                + COL_BOOKED_FOR_EMAIL + " TEXT NOT NULL, "
                + COL_BOOKED_FOR_NAME + " TEXT NOT NULL, "
                + COL_CREATED_BY_EMAIL + " TEXT NOT NULL, "
                + COL_BOOKING_DATE + " TEXT NOT NULL, "
                + COL_TIME_SLOT + " TEXT NOT NULL, "
                + COL_START_MINUTE + " INTEGER NOT NULL, "
                + COL_END_MINUTE + " INTEGER NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL, "
                + COL_CREATED_AT + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_BOOKING_ROOM_ID + ") REFERENCES "
                + TABLE_ROOMS + "(" + COL_ROOM_ID + ") ON DELETE CASCADE)";

        db.execSQL(createRoomsTable);
        db.execSQL(createBookingsTable);
        seedDefaultRooms(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        onCreate(db);
    }

    private void seedDefaultRooms(SQLiteDatabase db) {
        insertRoomSeed(db, "Meeting Room 1", "Meeting", 10);
        insertRoomSeed(db, "Meeting Room 2", "Meeting", 12);
        insertRoomSeed(db, "Meeting Room 3", "Meeting", 7);
        insertRoomSeed(db, "Meeting Room 4", "Meeting", 10);
        insertRoomSeed(db, "Meeting Room 5", "Meeting", 10);
        insertRoomSeed(db, "Seminar Room 1", "Seminar", 35);
        insertRoomSeed(db, "Seminar Room 2", "Seminar", 40);
    }

    private void insertRoomSeed(SQLiteDatabase db, String name, String type, int capacity) {
        ContentValues values = new ContentValues();
        values.put(COL_ROOM_NAME, name);
        values.put(COL_ROOM_TYPE, type);
        values.put(COL_CAPACITY, capacity);
        db.insert(TABLE_ROOMS, null, values);
    }

    @Override
    public List<Room> getRoomsForSlot(String bookingDate, int startMinute, int endMinute, boolean availableOnly) {
        List<Room> rooms = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT r." + COL_ROOM_ID + ", r." + COL_ROOM_NAME + ", r." + COL_ROOM_TYPE
                + ", r." + COL_CAPACITY
                + ", (SELECT b." + COL_BOOKED_FOR_NAME + " FROM " + TABLE_BOOKINGS + " b "
                + "WHERE b." + COL_BOOKING_ROOM_ID + " = r." + COL_ROOM_ID
                + " AND b." + COL_BOOKING_DATE + " = ? "
                + " AND b." + COL_STATUS + " IN ('APPROVED', 'PENDING', 'CANCEL_REQUESTED') "
                + " AND b." + COL_START_MINUTE + " < ? AND b." + COL_END_MINUTE + " > ? LIMIT 1) AS occupant_name"
                + ", (SELECT b." + COL_STATUS + " FROM " + TABLE_BOOKINGS + " b "
                + "WHERE b." + COL_BOOKING_ROOM_ID + " = r." + COL_ROOM_ID
                + " AND b." + COL_BOOKING_DATE + " = ? "
                + " AND b." + COL_STATUS + " IN ('APPROVED', 'PENDING', 'CANCEL_REQUESTED') "
                + " AND b." + COL_START_MINUTE + " < ? AND b." + COL_END_MINUTE + " > ? LIMIT 1) AS occupant_status "
                + "FROM " + TABLE_ROOMS + " r ORDER BY r." + COL_ROOM_ID + " ASC";

        String[] args = {
                bookingDate,
                String.valueOf(endMinute),
                String.valueOf(startMinute),
                bookingDate,
                String.valueOf(endMinute),
                String.valueOf(startMinute)
        };

        try (Cursor cursor = db.rawQuery(query, args)) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String type = cursor.getString(2);
                int capacity = cursor.getInt(3);
                String occupantName = cursor.isNull(4) ? "" : cursor.getString(4);
                String occupantStatus = cursor.isNull(5) ? "" : cursor.getString(5);
                boolean isBooked = !occupantStatus.isEmpty();

                if (availableOnly && isBooked) {
                    continue;
                }
                rooms.add(new Room(id, name, type, capacity, isBooked, occupantName, occupantStatus));
            }
        }
        return rooms;
    }

    @Override
    public boolean hasOverlappingBooking(int roomId, String bookingDate, int startMinute,
                                         int endMinute, long excludeBookingId) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_BOOKINGS
                + " WHERE " + COL_BOOKING_ROOM_ID + " = ? "
                + " AND " + COL_BOOKING_DATE + " = ? "
                + " AND " + COL_STATUS + " IN ('APPROVED', 'PENDING', 'CANCEL_REQUESTED') "
                + " AND " + COL_START_MINUTE + " < ? "
                + " AND " + COL_END_MINUTE + " > ? "
                + " AND " + COL_BOOKING_ID + " != ?";

        String[] args = {
                String.valueOf(roomId),
                bookingDate,
                String.valueOf(endMinute),
                String.valueOf(startMinute),
                String.valueOf(excludeBookingId)
        };

        try (Cursor cursor = db.rawQuery(query, args)) {
            return cursor.moveToFirst() && cursor.getInt(0) > 0;
        }
    }

    @Override
    public long insertBooking(int roomId, String bookedForEmail, String bookedForName,
                              String createdByEmail, String bookingDate, String timeSlot,
                              int startMinute, int endMinute, BookingStatus status) {
        SQLiteDatabase db = getWritableDatabase();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

        ContentValues values = new ContentValues();
        values.put(COL_BOOKING_ROOM_ID, roomId);
        values.put(COL_BOOKED_FOR_EMAIL, bookedForEmail.trim().toLowerCase(Locale.US));
        values.put(COL_BOOKED_FOR_NAME, bookedForName.trim());
        values.put(COL_CREATED_BY_EMAIL, createdByEmail.trim().toLowerCase(Locale.US));
        values.put(COL_BOOKING_DATE, bookingDate.trim());
        values.put(COL_TIME_SLOT, timeSlot.trim());
        values.put(COL_START_MINUTE, startMinute);
        values.put(COL_END_MINUTE, endMinute);
        values.put(COL_STATUS, status.name());
        values.put(COL_CREATED_AT, timestamp);

        return db.insert(TABLE_BOOKINGS, null, values);
    }

    @Override
    public List<Booking> getBookingsForUser(String userEmail) {
        String normalized = userEmail.trim().toLowerCase(Locale.US);
        String whereClause = "WHERE LOWER(b." + COL_BOOKED_FOR_EMAIL + ") = ? "
                + "OR LOWER(b." + COL_CREATED_BY_EMAIL + ") = ?";
        return queryBookings(whereClause, new String[]{normalized, normalized});
    }

    @Override
    public List<Booking> getAllBookings() {
        return queryBookings("", null);
    }

    @Override
    public List<Booking> getPendingRequests() {
        String whereClause = "WHERE b." + COL_STATUS + " IN ('PENDING', 'CANCEL_REQUESTED')";
        return queryBookings(whereClause, null);
    }

    @Override
    public int getPendingRequestCount() {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_BOOKINGS
                + " WHERE " + COL_STATUS + " IN ('PENDING', 'CANCEL_REQUESTED')";
        try (Cursor cursor = db.rawQuery(query, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    @Override
    public Booking getBookingById(long bookingId) {
        List<Booking> results = queryBookings(
                "WHERE b." + COL_BOOKING_ID + " = ?",
                new String[]{String.valueOf(bookingId)}
        );
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public boolean updateBookingStatus(long bookingId, BookingStatus newStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, newStatus.name());
        int rows = db.update(
                TABLE_BOOKINGS,
                values,
                COL_BOOKING_ID + " = ?",
                new String[]{String.valueOf(bookingId)}
        );
        return rows > 0;
    }

    @Override
    public boolean deleteBooking(long bookingId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(
                TABLE_BOOKINGS,
                COL_BOOKING_ID + " = ?",
                new String[]{String.valueOf(bookingId)}
        );
        return rows > 0;
    }

    private List<Booking> queryBookings(String whereClause, String[] args) {
        List<Booking> bookings = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT b." + COL_BOOKING_ID + ", b." + COL_BOOKING_ROOM_ID
                + ", r." + COL_ROOM_NAME + ", r." + COL_CAPACITY
                + ", b." + COL_BOOKED_FOR_EMAIL + ", b." + COL_BOOKED_FOR_NAME
                + ", b." + COL_CREATED_BY_EMAIL + ", b." + COL_BOOKING_DATE
                + ", b." + COL_TIME_SLOT + ", b." + COL_STATUS + ", b." + COL_CREATED_AT
                + " FROM " + TABLE_BOOKINGS + " b "
                + "INNER JOIN " + TABLE_ROOMS + " r ON b." + COL_BOOKING_ROOM_ID + " = r." + COL_ROOM_ID
                + " " + whereClause
                + " ORDER BY b." + COL_BOOKING_ID + " DESC";

        try (Cursor cursor = db.rawQuery(query, args)) {
            while (cursor.moveToNext()) {
                bookings.add(new Booking(
                        cursor.getLong(0),
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getInt(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getString(7),
                        cursor.getString(8),
                        BookingStatus.fromString(cursor.getString(9)),
                        cursor.getString(10)
                ));
            }
        }
        return bookings;
    }
}