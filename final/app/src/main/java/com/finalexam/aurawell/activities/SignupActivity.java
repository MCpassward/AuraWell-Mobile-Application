// filepath: [SignupActivity.java](http://_vscodecontentref_/0)
package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.finalexam.aurawell.database.DatabaseHelper;
import com.finalexam.aurawell.model.User;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;
import com.google.android.material.textfield.TextInputEditText;

public class SignupActivity extends AppCompatActivity {

    private TextView tvLogin;
    private Button btnSignUp;
    private TextInputEditText etFullName, etEmail, etChwId, etPassword, etConfirmPassword;
    private DatabaseHelper databaseHelper;
    private SharedPreferencesHelper sharedPreferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        databaseHelper = new DatabaseHelper(this);
        sharedPreferencesHelper = new SharedPreferencesHelper(this);

        initViews();
        setupLoginLink();
        setupSignUpButton();
    }

    private void initViews() {
        tvLogin = findViewById(R.id.tvLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etChwId = findViewById(R.id.etChwId);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
    }

    private void setupLoginLink() {
        // Make "Login" part clickable with link color
        String fullText = getString(R.string.already_have_account);
        String loginText = getString(R.string.login);

        SpannableString spannableString = new SpannableString(fullText);
        int startIndex = fullText.indexOf(loginText);
        int endIndex = startIndex + loginText.length();

        if (startIndex >= 0) {
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setColor(ContextCompat.getColor(SignupActivity.this, R.color.primary));
                    ds.setUnderlineText(false);
                }
            };

            spannableString.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        tvLogin.setText(spannableString);
        tvLogin.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void setupSignUpButton() {
        btnSignUp.setOnClickListener(v -> {
            String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String chwId = etChwId.getText() != null ? etChwId.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

            if (fullName.isEmpty() || email.isEmpty() || chwId.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (databaseHelper.emailExists(email.toLowerCase())) {
                Toast.makeText(this, "An account with this email already exists", Toast.LENGTH_SHORT).show();
                return;
            }

            // Use email as internal username so we don't need a separate username field
            User user = new User(fullName, email, email, password);
            user.setChwId(chwId);

            long newUserId = databaseHelper.addUser(user);

            if (newUserId == -1) {
                Toast.makeText(this, "Could not create account. Please try again.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save logged-in user ID and go to dashboard
            sharedPreferencesHelper.saveUserId((int) newUserId);

            Intent intent = new Intent(SignupActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
