package com.mypoly.sharedofficebooking;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.mypoly.sharedofficebooking.auth.RoleNavigationFactory;
import com.mypoly.sharedofficebooking.auth.SessionManager;
import com.mypoly.sharedofficebooking.model.User;
import com.mypoly.sharedofficebooking.network.UserRepository;

public class MainActivity extends AppCompatActivity {
    private EditText etStaffEmail;
    private EditText etPassword;
    private TextView tvLoginError;
    private ProgressBar progressLogin;
    private Button btnLogIn;

    private SessionManager sessionManager;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            startActivity(RoleNavigationFactory.createHomeIntent(this, sessionManager.getUserRole()));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        userRepository = new UserRepository();

        etStaffEmail = findViewById(R.id.etStaffEmail);
        etPassword = findViewById(R.id.etPassword);
        tvLoginError = findViewById(R.id.tvLoginError);
        progressLogin = findViewById(R.id.progressLogin);
        btnLogIn = findViewById(R.id.btnLogIn);

        btnLogIn.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String identifier = etStaffEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        tvLoginError.setVisibility(View.GONE);

        if (identifier.isEmpty()) {
            showError("Please enter your staff email or username.");
            etStaffEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter your password.");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);
        userRepository.authenticate(identifier, password, result -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            setLoading(false);
            if (result.isSuccess() && result.getData() != null) {
                User authenticatedUser = result.getData();
                sessionManager.createSession(authenticatedUser);
                etPassword.setText("");
                startActivity(RoleNavigationFactory.createHomeIntent(this, authenticatedUser.getRole()));
                finish();
            } else {
                showError(result.getMessage());
            }
        });
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogIn.setEnabled(!loading);
        etStaffEmail.setEnabled(!loading);
        etPassword.setEnabled(!loading);
    }

    private void showError(String message) {
        tvLoginError.setText(message);
        tvLoginError.setVisibility(View.VISIBLE);
    }
}