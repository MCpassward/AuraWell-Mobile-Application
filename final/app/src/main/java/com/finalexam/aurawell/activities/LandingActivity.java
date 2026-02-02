package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class LandingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        com.finalexam.aurawell.utils.SharedPreferencesHelper prefs = new com.finalexam.aurawell.utils.SharedPreferencesHelper(this);
        
        // Skip landing if not first run
        if (!prefs.isFirstRun()) {
            if (prefs.isLoggedIn()) {
                startActivity(new Intent(this, DashboardActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
            return;
        }

        setContentView(R.layout.activity_landing);

        Button btnGetStarted = findViewById(R.id.btnGetStarted);
        Button btnRegister = findViewById(R.id.btnRegister);
        
        btnGetStarted.setOnClickListener(v -> {
            prefs.setFirstRunComplete();
            Intent intent = new Intent(LandingActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
        
        // Register button goes to registration
        btnRegister.setOnClickListener(v -> {
            prefs.setFirstRunComplete();
            Intent intent = new Intent(LandingActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish();
        });
    }
}

