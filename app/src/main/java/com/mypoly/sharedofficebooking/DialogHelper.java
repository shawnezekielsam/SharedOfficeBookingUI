package com.mypoly.sharedofficebooking;

import android.app.Activity;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;

public class DialogHelper {

    public static void showLogoutConfirmation(Activity currentActivity) {
        new AlertDialog.Builder(currentActivity)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out of your account?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    Intent intent = new Intent(currentActivity, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    currentActivity.startActivity(intent);
                    currentActivity.finish();
                })
                .setNegativeButton("Go Back", (dialog, which) -> dialog.dismiss())
                .show();
    }
}