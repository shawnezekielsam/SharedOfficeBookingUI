package com.mypoly.sharedofficebooking.auth;

import android.content.Context;
import android.content.SharedPreferences;

import com.mypoly.sharedofficebooking.model.User;
import com.mypoly.sharedofficebooking.model.UserRole;

public class SessionManager {
    private static final String PREF_NAME = "shared_office_session_prefs";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_SELECTED_DATE = "selected_date";
    private static final String KEY_SELECTED_TIME_SLOT = "selected_time_slot";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void createSession(User user) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USERNAME, user.getUsername())
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_FULL_NAME, user.getFullName())
                .putString(KEY_ROLE, user.getRole().toApiValue())
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false)
                && !getEmail().isEmpty()
                && !getUsername().isEmpty();
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    public UserRole getUserRole() {
        return UserRole.fromApiValue(prefs.getString(KEY_ROLE, "employee"));
    }

    public void saveSelectedSlot(String date, String timeSlot) {
        prefs.edit()
                .putString(KEY_SELECTED_DATE, date)
                .putString(KEY_SELECTED_TIME_SLOT, timeSlot)
                .apply();
    }

    public String getSelectedDate(String fallbackDate) {
        return prefs.getString(KEY_SELECTED_DATE, fallbackDate);
    }

    public String getSelectedTimeSlot(String fallbackSlot) {
        return prefs.getString(KEY_SELECTED_TIME_SLOT, fallbackSlot);
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}