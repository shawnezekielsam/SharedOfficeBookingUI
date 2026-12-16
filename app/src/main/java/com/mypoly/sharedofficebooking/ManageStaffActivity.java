package com.mypoly.sharedofficebooking;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mypoly.sharedofficebooking.adapter.UserAdapter;
import com.mypoly.sharedofficebooking.auth.RoleGuard;
import com.mypoly.sharedofficebooking.auth.SessionManager;
import com.mypoly.sharedofficebooking.model.User;
import com.mypoly.sharedofficebooking.model.UserRole;
import com.mypoly.sharedofficebooking.network.UserRepository;

import java.util.List;

public class ManageStaffActivity extends AppCompatActivity {
    private ProgressBar progressStaff;
    private TextView tvEmptyStaff;
    private UserAdapter userAdapter;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!RoleGuard.enforceRole(this, UserRole.MANAGER)) {
            return;
        }

        setContentView(R.layout.activity_manage_staff);

        SessionManager sessionManager = new SessionManager(this);
        userRepository = new UserRepository();

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnLogOut = findViewById(R.id.btnLogOut);
        Button btnRefreshStaff = findViewById(R.id.btnRefreshStaff);
        Button btnAddStaff = findViewById(R.id.btnAddStaff);
        progressStaff = findViewById(R.id.progressStaff);
        tvEmptyStaff = findViewById(R.id.tvEmptyStaff);
        RecyclerView rvStaffList = findViewById(R.id.rvStaffList);

        rvStaffList.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(sessionManager.getUsername(), new UserAdapter.OnUserActionListener() {
            @Override
            public void onEditUser(User user) {
                fetchAndEditUser(user.getUsername());
            }

            @Override
            public void onDeleteUser(User user) {
                confirmDeleteUser(user);
            }
        });
        rvStaffList.setAdapter(userAdapter);

        btnBack.setOnClickListener(v -> finish());
        btnLogOut.setOnClickListener(v -> DialogHelper.showLogoutConfirmation(this));
        btnRefreshStaff.setOnClickListener(v -> loadAllUsers());
        btnAddStaff.setOnClickListener(v -> showStaffFormDialog(null));

        loadAllUsers();
    }

    private void loadAllUsers() {
        setLoading(true);
        userRepository.readAllUsers(result -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            setLoading(false);
            if (result.isSuccess() && result.getData() != null) {
                List<User> users = result.getData();
                userAdapter.submitList(users);
                tvEmptyStaff.setVisibility(users.isEmpty() ? View.VISIBLE : View.GONE);
            } else {
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchAndEditUser(String username) {
        setLoading(true);
        userRepository.readUser(username, result -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            setLoading(false);
            if (result.isSuccess() && result.getData() != null) {
                showStaffFormDialog(result.getData());
            } else {
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showStaffFormDialog(User existingUser) {
        boolean isEdit = (existingUser != null);
        View formView = LayoutInflater.from(this).inflate(R.layout.dialog_staff_form, null);

        EditText etUsername = formView.findViewById(R.id.etFormUsername);
        EditText etPassword = formView.findViewById(R.id.etFormPassword);
        EditText etFirstname = formView.findViewById(R.id.etFormFirstname);
        EditText etLastname = formView.findViewById(R.id.etFormLastname);
        EditText etEmail = formView.findViewById(R.id.etFormEmail);
        EditText etContact = formView.findViewById(R.id.etFormContact);
        RadioGroup rgRole = formView.findViewById(R.id.rgFormRole);

        if (isEdit) {
            etUsername.setText(existingUser.getUsername());
            etPassword.setHint("Leave blank to keep existing password");
            etFirstname.setText(existingUser.getFirstname());
            etLastname.setText(existingUser.getLastname());
            etEmail.setText(existingUser.getEmail());
            etContact.setText(existingUser.getContact());
            rgRole.check(existingUser.getRole() == UserRole.MANAGER
                    ? R.id.rbRoleManager
                    : R.id.rbRoleEmployee);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Update Staff Account" : "Create Staff Account")
                .setView(formView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(isEdit ? "Update" : "Create", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positive.setOnClickListener(v -> {
                String username = etUsername.getText().toString().trim();
                String passwordInput = etPassword.getText().toString();
                String password = (isEdit && passwordInput.isEmpty())
                        ? existingUser.getPassword()
                        : passwordInput;
                String firstname = etFirstname.getText().toString().trim();
                String lastname = etLastname.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String contact = etContact.getText().toString().trim();
                String roleValue = (rgRole.getCheckedRadioButtonId() == R.id.rbRoleManager)
                        ? "manager"
                        : "employee";

                User userPayload = new User(username, password, firstname, lastname, email, contact, roleValue);
                dialog.dismiss();
                setLoading(true);

                if (isEdit) {
                    userRepository.updateUser(existingUser.getUsername(), userPayload, result -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        setLoading(false);
                        Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                        if (result.isSuccess()) {
                            loadAllUsers();
                        }
                    });
                } else {
                    userRepository.createUser(userPayload, result -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        setLoading(false);
                        Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                        if (result.isSuccess()) {
                            loadAllUsers();
                        }
                    });
                }
            });
        });

        dialog.show();
    }

    private void confirmDeleteUser(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Staff Account")
                .setMessage("Delete " + user.getFullName() + " (" + user.getUsername() + ") from the API?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    setLoading(true);
                    userRepository.deleteUser(user.getUsername(), result -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        setLoading(false);
                        Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
                        if (result.isSuccess()) {
                            loadAllUsers();
                        }
                    });
                })
                .show();
    }

    private void setLoading(boolean loading) {
        progressStaff.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}