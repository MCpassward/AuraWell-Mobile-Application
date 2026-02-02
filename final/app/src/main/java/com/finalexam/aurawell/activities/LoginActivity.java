package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.finalexam.aurawell.database.DatabaseHelper;
import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.model.User;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Login Activity - CHW Authentication
 * Uses local database for authentication (no backend required)
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private com.google.android.material.textfield.TextInputLayout tilPassword;
    private MaterialButton btnLogin, btnGoToRegister;
    private SharedPreferencesHelper prefsHelper;
    private FhirDatabaseHelper dbHelper;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_login);

            // Initialize helpers
            prefsHelper = new SharedPreferencesHelper(this);
            dbHelper = new FhirDatabaseHelper(this);
            databaseHelper = new DatabaseHelper(this);

            // Check if already logged in
            if (prefsHelper.isLoggedIn()) {
                LogHelper.i("Login", "User already logged in, redirecting to dashboard");
                navigateToDashboard();
                return;
            }

            // Initialize views
            initViews();
            setupTextWatcher();
            setupClickListeners();

            LogHelper.i("Login", "LoginActivity initialized");

        } catch (Exception e) {
            ErrorHandler.handleError(this, "Login", "Error initializing login screen", e);
        }
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tilPassword = findViewById(R.id.tilPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
    }

    private void setupTextWatcher() {
        // Real-time Password Validation
        etPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String password = s.toString();
                if (password.isEmpty()) {
                    tilPassword.setError(null);
                } else if (password.length() < 8) {
                    tilPassword.setError("Password must be at least 8 characters");
                } else if (!password.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$")) {
                    tilPassword.setError("Password must contain: uppercase, lowercase, number, and special char");
                } else {
                    tilPassword.setError(null);
                }
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());
        btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void handleLogin() {
        try {
            // Get input values
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            // Validate inputs
            if (email.isEmpty()) {
                ErrorHandler.showInfo(this, getString(R.string.error_empty_field));
                etEmail.requestFocus();
                return;
            }

            if (password.isEmpty()) {
                ErrorHandler.showInfo(this, getString(R.string.error_empty_field));
                etPassword.requestFocus();
                return;
            }

            // Check database for user credentials
            User user = databaseHelper.getUser(email.toLowerCase(), password);
            
            if (user != null) {
                // User found and password matches
                // Get user details
                String fullName = user.getFullName() != null ? user.getFullName() : "CHW User";
                String username = user.getUsername() != null ? user.getUsername() : email;
                String practitionerId = user.getChwId() != null ? user.getChwId() : "chw-" + user.getId();
                String phone = user.getPhone() != null ? user.getPhone() : "";
                
                // Save user session with all user data
                prefsHelper.saveUserSession(user.getId(), username, fullName, practitionerId);
                prefsHelper.saveEmail(user.getEmail() != null ? user.getEmail() : email);
                if (phone != null && !phone.isEmpty()) {
                    prefsHelper.savePhone(phone);
                }
                
                // Restore user-specific profile picture path if it exists
                String savedProfilePath = prefsHelper.getSharedPreferences().getString("profile_picture_path_" + user.getId(), null);
                if (savedProfilePath != null && new java.io.File(savedProfilePath).exists()) {
                    prefsHelper.saveProfilePicturePath(savedProfilePath);
                }
                
                LogHelper.i("Login", "Login successful for: " + email + " (ID: " + user.getId() + ")");
                ErrorHandler.showSuccess(this, getString(R.string.success_login));
                
                navigateToDashboard();
            } else {
                // Also check demo credentials for backward compatibility
                if (validateDemoCredentials(email, password)) {
                    prefsHelper.saveUserSession(1, email, "Demo CHW", "chw-001");
                    LogHelper.i("Login", "Login successful (demo) for: " + email);
                    ErrorHandler.showSuccess(this, getString(R.string.success_login));
                    navigateToDashboard();
                } else {
                    ErrorHandler.showInfo(this, getString(R.string.error_login_failed));
                    LogHelper.w("Login", "Login failed for: " + email);
                }
            }

        } catch (Exception e) {
            ErrorHandler.handleError(this, "Login", "Login error", e);
        }
    }

    /**
     * Demo credentials for backward compatibility
     * Only used if database lookup fails
     */
    private boolean validateDemoCredentials(String email, String password) {
        // Demo credentials for testing
        return (email.equals("chw@aurawell.com") && password.equals("password")) ||
                (email.equals("demo") && password.equals("demo"));
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish(); // Prevent back navigation to login
    }
}
