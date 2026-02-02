package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.finalexam.aurawell.database.DatabaseHelper;
import com.finalexam.aurawell.model.User;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etLicense;
    private TextInputEditText etPassword;
    private Button btnSave;
    private Button btnCancel;
    private DatabaseHelper databaseHelper;
    private SharedPreferencesHelper sharedPreferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        databaseHelper = new DatabaseHelper(this);
        sharedPreferencesHelper = new SharedPreferencesHelper(this);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etLicense = findViewById(R.id.etLicense);
        etPassword = findViewById(R.id.etPassword);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        loadCurrentUser();
        setupClickListeners();
    }

    private void loadCurrentUser() {
        int userId = sharedPreferencesHelper.getUserId();
        if (userId == -1) {
            return;
        }
        User user = databaseHelper.getUserById(userId);
        if (user != null) {
            etFullName.setText(user.getFullName());
            etEmail.setText(user.getEmail());
            etPhone.setText(user.getPhone());
            etLicense.setText(user.getChwId());
            etPassword.setText(user.getPassword());
        }
    }

    private void setupClickListeners() {
        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
            String license = etLicense.getText() != null ? etLicense.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Basic password validation
            if (password.length() < 4) {
                 Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                 return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = sharedPreferencesHelper.getUserId();
            if (userId == -1) {
                Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = databaseHelper.getUserById(userId);
            if (user == null) {
                Toast.makeText(this, "Unable to load profile", Toast.LENGTH_SHORT).show();
                return;
            }

            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setChwId(license);
            user.setPassword(password);

            long result = databaseHelper.updateUser(user);
            if (result > 0) {
                // Also update SharedPreferences for faster access
                sharedPreferencesHelper.saveFullName(fullName);
                sharedPreferencesHelper.saveEmail(email);
                sharedPreferencesHelper.savePhone(phone);
                sharedPreferencesHelper.savePractitionerId(license);

                Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Could not update profile", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

