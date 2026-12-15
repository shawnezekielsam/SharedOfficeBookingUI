package com.mypoly.sharedofficebooking.auth;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.mypoly.sharedofficebooking.MainActivity;
import com.mypoly.sharedofficebooking.model.UserRole;

public final class RoleGuard {
    private RoleGuard() {
    }

    public static boolean enforceRole(Activity activity, UserRole requiredRole) {
        SessionManager session = new SessionManager(activity);
        if (!session.isLoggedIn()) {
            redirectToLogin(activity, "Please log in to continue.");
            return false;
        }
        if (session.getUserRole() != requiredRole) {
            redirectToLogin(activity, "Access denied for your user role.");
            return false;
        }
        return true;
    }

    private static void redirectToLogin(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(activity, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}