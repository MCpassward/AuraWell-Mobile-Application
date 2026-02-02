package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.finalexam.aurawell.database.DatabaseHelper;
import com.finalexam.aurawell.model.User;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Registration Activity for CHW users
 */
public class RegisterActivity extends AppCompatActivity {
    
    private TextInputEditText etFullName, etEmail, etPhone, etUsername, etPassword, etConfirmPassword, etRegLicense;
    private com.google.android.material.textfield.TextInputLayout tilPhone, tilPassword;
    private MaterialButton btnRegister, btnGoToLogin;
    private DatabaseHelper databaseHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_register);
            
            databaseHelper = new DatabaseHelper(this);
            
            initViews();
            setupTextWatchers();
            setupClickListeners();
            
            LogHelper.i("Register", "RegisterActivity initialized");
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "Register", "Error initializing registration", e);
        }
    }
    
    private void initViews() {
        etFullName = findViewById(R.id.etRegFullName);
        etEmail = findViewById(R.id.etRegEmail);
        etPhone = findViewById(R.id.etRegPhone);
        etRegLicense = findViewById(R.id.etRegLicense);
        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etRegConfirmPassword);
        
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);
    }

    private void setupTextWatchers() {
        // Real-time Phone Validation
        etPhone.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String phone = s.toString();
                if (!phone.isEmpty() && !phone.matches("\\+?250\\s?\\d{9}")) {
                    tilPhone.setError("Invalid phone format. Use: +250 788 123 456");
                } else {
                    tilPhone.setError(null);
                }
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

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
        btnRegister.setOnClickListener(v -> handleRegistration());
        btnGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }
    
    private void handleRegistration() {
        try {
            String fullName = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String license = etRegLicense.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();
            
            // Validation
            if (fullName.isEmpty()) {
                ErrorHandler.showInfo(this, "Please enter your full name");
                etFullName.requestFocus();
                return;
            }
            
            if (email.isEmpty()) {
                ErrorHandler.showInfo(this, "Email is required");
                etEmail.requestFocus();
                return;
            }
            
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                ErrorHandler.showInfo(this, "Please enter a valid email address (e.g., name@example.com)");
                etEmail.requestFocus();
                return;
            }
            
            if (phone.isEmpty()) {
                ErrorHandler.showInfo(this, "Phone number is required");
                etPhone.requestFocus();
                return;
            }
            
            // Rwanda phone format: +250 followed by 9 digits
            if (!phone.matches("\\+?250\\s?\\d{9}")) {
                ErrorHandler.showInfo(this, "Invalid phone format. Use: +250 788 123 456");
                etPhone.requestFocus();
                return;
            }

            if (license.isEmpty()) {
                ErrorHandler.showInfo(this, "CHW License ID is required");
                etRegLicense.requestFocus();
                return;
            }
            
            if (username.isEmpty()) {
                ErrorHandler.showInfo(this, "Please enter a username");
                etUsername.requestFocus();
                return;
            }
            
            if (password.isEmpty() || password.length() < 8) {
                ErrorHandler.showInfo(this, "Password must be at least 8 characters");
                etPassword.requestFocus();
                return;
            }

            // Strong password check: at least 1 uppercase, 1 lowercase, 1 number, 1 special char
            if (!password.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$")) {
                ErrorHandler.showInfo(this, "Password must contain: uppercase, lowercase, number, and special char");
                etPassword.requestFocus();
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                ErrorHandler.showInfo(this, getString(R.string.error_password_mismatch));
                etConfirmPassword.requestFocus();
                return;
            }
            
            // Check if email already exists
            if (databaseHelper.emailExists(email.toLowerCase())) {
                ErrorHandler.showInfo(this, "An account with this email already exists");
                etEmail.requestFocus();
                return;
            }
            
            // Create User object and save to database
            // User constructor: (fullName, username, email, password)
            User user = new User(fullName, username, email.toLowerCase(), password);
            user.setPhone(phone); // Set phone number
            user.setChwId(license); // Set CHW ID
            long newUserId = databaseHelper.addUser(user);
            
            if (newUserId == -1) {
                ErrorHandler.showInfo(this, "Registration failed. Please try again.");
                return;
            }
            
            // Save user info to SharedPreferences (but don't mark as logged in)
            SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
            // Save user data but don't mark as logged in - user must login after registration
            prefsHelper.saveEmail(email);
            prefsHelper.saveFullName(fullName);
            prefsHelper.savePhone(phone);
            prefsHelper.saveUsername(username);
            prefsHelper.savePractitionerId(license);
            // Explicitly NOT setting isLoggedIn to true - user must login
            
            LogHelper.i("Register", "Registration successful for: " + username + " (ID: " + newUserId + ")");
            
            // Show success dialog with option to go to login
            showRegistrationSuccessDialog();
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "Register", "Registration error", e);
        }
    }
    
    private void showRegistrationSuccessDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Registration Successful!")
            .setMessage("Your account has been created successfully. Please login to continue.")
            .setPositiveButton("Go to Login", (dialog, which) -> {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            })
            .setCancelable(false)
            .show();
    }
}

