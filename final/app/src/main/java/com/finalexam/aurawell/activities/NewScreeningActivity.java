package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.finalexam.aurawell.utils.WellnessTimerManager;

public class NewScreeningActivity extends AppCompatActivity {

    private RadioGroup rgScreeningType;
    private RadioButton rbPatientScreening;
    private RadioButton rbSelfScreening;
    private Button btnStartScreening;
    private WellnessTimerManager timerManager;
    private int selectedType = 1; // 1 = patient (default), 2 = self, 0 = none

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_screening);

        timerManager = new WellnessTimerManager(this);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        rgScreeningType = findViewById(R.id.rgScreeningType);
        rbPatientScreening = findViewById(R.id.rbPatientScreening);
        rbSelfScreening = findViewById(R.id.rbSelfScreening);
        btnStartScreening = findViewById(R.id.btnStartScreening);

        setupSelectionBehavior();

        btnStartScreening.setOnClickListener(v -> {
            if (timerManager.isOnBreak()) {
                long minutesRemaining = Math.max(1, timerManager.getMillisRemaining() / 60000);
                new AlertDialog.Builder(this)
                        .setTitle("Break in progress")
                        .setMessage("You are currently on a recovery break.\n\n" +
                                "Remaining break time: ~" + minutesRemaining + " minutes.\n\n" +
                                "To protect your wellbeing, you can start new screenings once the break ends.")
                        .setPositiveButton("OK", null)
                        .setCancelable(false)
                        .show();
                return;
            }

            if (selectedType == 0) {
                android.widget.Toast.makeText(this, "Please choose Patient or Self screening", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            // Navigate based on selection type
            if (selectedType == 1) {
                // PATIENT screening - go to PatientListActivity to select a patient
                Intent intent = new Intent(NewScreeningActivity.this, PatientListActivity.class);
                intent.putExtra("fromScreening", true);
                startActivity(intent);
            } else if (selectedType == 2) {
                // SELF screening - go directly to questionnaire
                Intent intent = new Intent(NewScreeningActivity.this, ScreeningQuestionnaireActivity.class);
                intent.putExtra("isSelfScreening", true);
                startActivity(intent);
            }
        });
    }

    /**
     * Ensure only one screening type is selected at a time and allow tap-again to unselect.
     * Because the RadioButtons are inside CardViews, we manage the selection manually.
     */
    private void setupSelectionBehavior() {
        // Initial state: patient selected
        rbPatientScreening.setChecked(true);
        rbSelfScreening.setChecked(false);
        selectedType = 1;

        rbPatientScreening.setOnClickListener(v -> {
            if (selectedType == 1) {
                // Tap again to clear selection
                rbPatientScreening.setChecked(false);
                selectedType = 0;
            } else {
                rbPatientScreening.setChecked(true);
                rbSelfScreening.setChecked(false);
                selectedType = 1;
            }
        });

        rbSelfScreening.setOnClickListener(v -> {
            if (selectedType == 2) {
                // Tap again to clear selection
                rbSelfScreening.setChecked(false);
                selectedType = 0;
            } else {
                rbSelfScreening.setChecked(true);
                rbPatientScreening.setChecked(false);
                selectedType = 2;
            }
        });
    }
}


