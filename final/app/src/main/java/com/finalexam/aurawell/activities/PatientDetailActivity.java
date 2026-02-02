package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.finalexam.aurawell.adapter.ScreeningHistoryAdapter;
import com.finalexam.aurawell.model.ScreeningHistory;
import java.util.ArrayList;
import java.util.List;

public class PatientDetailActivity extends AppCompatActivity {

    private TextView tvPatientName, tvPatientId, tvAge, tvGender, tvCity, tvPhone, tvTotalScreenings;
    private RecyclerView rvScreeningHistory;
    private FhirDatabaseHelper dbHelper;
    private String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_detail);

        dbHelper = new FhirDatabaseHelper(this);

        // Get patient ID from intent
        patientId = getIntent().getStringExtra("patientId");
        if (patientId == null || patientId.isEmpty()) {
            ErrorHandler.showInfo(this, "Patient not found");
            finish();
            return;
        }

        // Setup header
        try {
            findViewById(R.id.btnBack).setOnClickListener(v -> finish());
            ((TextView)findViewById(R.id.tvHeaderTitle)).setText("Patient Details");
        } catch (Exception ignored) {}

        initViews();
        loadPatientData();
        loadScreeningHistory();
    }

    private void initViews() {
        tvPatientName = findViewById(R.id.tvPatientName);
        tvPatientId = findViewById(R.id.tvPatientId);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvCity = findViewById(R.id.tvCity);
        tvPhone = findViewById(R.id.tvPhone);
        tvTotalScreenings = findViewById(R.id.tvTotalScreenings);
        rvScreeningHistory = findViewById(R.id.rvScreeningHistory);

        rvScreeningHistory.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadPatientData() {
        try {
            Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT * FROM " + FhirDatabaseHelper.TABLE_PATIENTS +
                            " WHERE " + FhirDatabaseHelper.COL_FHIR_ID + " = ?",
                    new String[]{patientId});

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_NAME);
                int genderIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_GENDER);
                int cityIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_CITY);
                int phoneIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_PHONE);
                int birthDateIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_BIRTH_DATE);

                if (nameIndex >= 0) {
                    String name = cursor.getString(nameIndex);
                    tvPatientName.setText(name != null ? name : "Unknown");
                }

                if (genderIndex >= 0) {
                    String gender = cursor.getString(genderIndex);
                    if (gender != null && !gender.isEmpty()) {
                        tvGender.setText(gender.substring(0, 1).toUpperCase() + gender.substring(1).toLowerCase());
                    } else {
                        tvGender.setText("Unknown");
                    }
                }

                if (cityIndex >= 0) {
                    String city = cursor.getString(cityIndex);
                    tvCity.setText(city != null ? city : "Unknown");
                }

                if (phoneIndex >= 0) {
                    String phone = cursor.getString(phoneIndex);
                    tvPhone.setText(phone != null ? phone : "N/A");
                }

                // Calculate age from birthDate
                if (birthDateIndex >= 0) {
                    String birthDate = cursor.getString(birthDateIndex);
                    if (birthDate != null && !birthDate.isEmpty()) {
                        try {
                            int age = com.finalexam.aurawell.model.PatientItem.calculateAge(birthDate);
                            tvAge.setText(age + " years");
                        } catch (Exception e) {
                            LogHelper.e("PatientDetail", "Error parsing date: " + birthDate, e);
                            tvAge.setText("Unknown");
                        }
                    } else {
                        tvAge.setText("Unknown");
                    }
                } else {
                    tvAge.setText("Unknown");
                }

                tvPatientId.setText(patientId);
                tvTotalScreenings.setText("0 screenings");

                cursor.close();

                LogHelper.i("PatientDetail", "Loaded patient data for: " + patientId);
            } else {
                ErrorHandler.showInfo(this, "Patient data not found");
                if (cursor != null) cursor.close();
                finish();
            }
        } catch (Exception e) {
            LogHelper.e("PatientDetail", "Error loading patient data", e);
            ErrorHandler.showInfo(this, "Error loading patient details");
        }
    }

    private void loadScreeningHistory() {
        if (patientId == null) return;
        List<ScreeningHistory> historyList = new ArrayList<>();
        int totalScreenings = 0;

        try {
            // Query screenings for this patient
            android.database.Cursor cursor = dbHelper.getReadableDatabase().query(
                    FhirDatabaseHelper.TABLE_SCREENINGS,
                    null,
                    FhirDatabaseHelper.COL_SCREENING_PATIENT_ID + " = ?",
                    new String[]{patientId},
                    null, null,
                    FhirDatabaseHelper.COL_CREATED_AT + " DESC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                totalScreenings = cursor.getCount();

                int scoreIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_SCORE);
                int dateIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_DATE);
                int createdAtIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_CREATED_AT);
                int fhirIdIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_FHIR_ID);

                do {
                    int score = cursor.getInt(scoreIndex);
                    String date = cursor.getString(dateIndex);
                    long createdAt = cursor.getLong(createdAtIndex);
                    String id = cursor.getString(fhirIdIndex);
                    String severity = ScreeningHistory.getSeverityFromScore(score);

                    // Use patient name from TextView or failover to ID
                    String currentName = tvPatientName.getText().toString();
                    String patientNameStr = (currentName != null && !currentName.isEmpty() && !currentName.equals("Unknown")) ? currentName : patientId;

                    historyList.add(new ScreeningHistory(id, patientId, patientNameStr, score, severity, date, "", createdAt));
                } while (cursor.moveToNext());

                cursor.close();
            }


            
            // Update Latest Assessment Card
            if (totalScreenings > 0 && !historyList.isEmpty()) {
                ScreeningHistory latest = historyList.get(0);
                
                TextView tvLatestScore = findViewById(R.id.tvLatestScore);
                TextView tvLatestSeverity = findViewById(R.id.tvLatestSeverity);
                TextView tvLatestDate = findViewById(R.id.tvLatestDate);
                TextView tvLatestRecommendation = findViewById(R.id.tvLatestRecommendation);
                android.view.View latestScoreCircle = findViewById(R.id.latestScoreCircle);
                
                if (tvLatestScore != null) tvLatestScore.setText(String.valueOf(latest.getTotalScore()));
                if (tvLatestSeverity != null) tvLatestSeverity.setText(latest.getSeverity());
                if (tvLatestDate != null) tvLatestDate.setText(latest.getDate());
                
                // Set color and recommendation based on severity
                // derived from PHQ-9 standard
                int color = ScreeningHistory.getSeverityColor(latest.getSeverity());
                String recommendation;
                
                int score = latest.getTotalScore();
                if (score >= 20) {
                    recommendation = "Immediate professional intervention required";
                } else if (score >= 15) {
                    recommendation = "Active treatment and referral recommended";
                } else if (score >= 10) {
                    recommendation = "Treatment plan, counseling and follow-up";
                } else if (score >= 5) {
                    recommendation = "Watchful waiting and monitoring advised";
                } else {
                    recommendation = "No specific intervention needed";
                }
                
                if (latestScoreCircle != null) {
                    android.graphics.drawable.GradientDrawable background = (android.graphics.drawable.GradientDrawable) latestScoreCircle.getBackground();
                    if (background != null) background.setColor(color);
                }
                
                if (tvLatestRecommendation != null) tvLatestRecommendation.setText(recommendation);
                
                findViewById(R.id.cardLatestAssessment).setVisibility(android.view.View.VISIBLE);
            } else {
                findViewById(R.id.cardLatestAssessment).setVisibility(android.view.View.GONE);
            }

            tvTotalScreenings.setText(totalScreenings + " screenings");

            ScreeningHistoryAdapter adapter = new ScreeningHistoryAdapter(historyList, item -> {
                // Future: show screening details
            });
            rvScreeningHistory.setAdapter(adapter);

            LogHelper.i("PatientDetail", "Loaded " + totalScreenings + " screenings");

        } catch (Exception e) {
            LogHelper.e("PatientDetail", "Error loading history", e);
        }
    }
}
