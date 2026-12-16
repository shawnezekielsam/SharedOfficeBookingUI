package com.mypoly.sharedofficebooking;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.mypoly.sharedofficebooking.auth.RoleGuard;
import com.mypoly.sharedofficebooking.model.UserRole;

public class ManagerAllRoomsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RoleGuard.enforceRole(this, UserRole.MANAGER);
    }
}