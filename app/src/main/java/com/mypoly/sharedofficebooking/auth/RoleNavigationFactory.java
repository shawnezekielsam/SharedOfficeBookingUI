package com.mypoly.sharedofficebooking.auth;

import android.content.Context;
import android.content.Intent;

import com.mypoly.sharedofficebooking.AvailableRoomsActivity;
import com.mypoly.sharedofficebooking.ManagerAllRoomsActivity;
import com.mypoly.sharedofficebooking.model.UserRole;

public final class RoleNavigationFactory {
    private RoleNavigationFactory() {
    }

    public static Intent createHomeIntent(Context context, UserRole role) {
        Class<?> targetActivity = (role == UserRole.MANAGER)
                ? ManagerAllRoomsActivity.class
                : AvailableRoomsActivity.class;
        Intent intent = new Intent(context, targetActivity);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }
}