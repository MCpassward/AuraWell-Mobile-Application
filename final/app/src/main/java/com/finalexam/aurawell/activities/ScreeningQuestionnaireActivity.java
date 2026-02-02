package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.finalexam.aurawell.model.Phq9Question;
import com.finalexam.aurawell.utils.DashboardDataHelper;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.finalexam.aurawell.utils.Phq9Questionnaire;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.Map;

public class ScreeningQuestionnaireActivity extends AppCompatActivity {

    private TextView tvQuestionNumber, tvQuestion;
    private RadioGroup rgAnswers;
    private RadioButton rbNotAtAll, rbSeveralDays, rbMoreThanHalf, rbNearlyEveryday;
    private MaterialButton btnPrevious, btnNext;

    private int currentQuestionIndex = 0;
    private final int totalQuestions = Phq9Questionnaire.getTotalQuestions();
    private final Map<Integer, Integer> answers = new HashMap<>();
    private String patientId = "PAT-001";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_screening_questionnaire);

            // Check if patient ID provided (from patient list)
            if (getIntent().hasExtra("patientId")) {
                patientId = getIntent().getStringExtra("patientId");
                startScreening();
            } else {
                // Show self/patient selection dialog
                showScreeningTypeDialog();
            }

            LogHelper.i("Screening", "ScreeningQuestionnaireActivity initialized");

        } catch (Exception e) {
            ErrorHandler.handleError(this, "Screening", "Error initializing screening", e);
        }
    }

    private void showScreeningTypeDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Who is this screening for?")
                .setMessage("Please select:")
                .setPositiveButton("Myself (CHW)", (dialog, which) -> {
                    patientId = "SELF";
                    startScreening();
                })
                .setNegativeButton("A Patient", (dialog, which) -> {
                    // Navigate to Patient List to select a patient
                    Intent intent = new Intent(this, PatientListActivity.class);
                    // Pass a flag to indicate we're selecting for screening
                    intent.putExtra("selectForScreening", true);
                    startActivity(intent);
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    private void startScreening() {
        // Setup header
        try {
            findViewById(R.id.btnBack).setOnClickListener(v -> finish());
            ((TextView) findViewById(R.id.tvHeaderTitle)).setText("PHQ-9 Screening");
        } catch (Exception ignored) {
        }

        initViews();
        setupClickListeners();
        loadQuestion(currentQuestionIndex);
    }

    private void initViews() {
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvQuestion = findViewById(R.id.tvQuestion);
        rgAnswers = findViewById(R.id.rgAnswers);
        rbNotAtAll = findViewById(R.id.rbNotAtAll);
        rbSeveralDays = findViewById(R.id.rbSeveralDays);
        rbMoreThanHalf = findViewById(R.id.rbMoreThanHalf);
        rbNearlyEveryday = findViewById(R.id.rbNearlyEveryday);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);

        // Fix: Make sure radio buttons respond to clicks properly
        rbNotAtAll.setOnClickListener(v -> rgAnswers.check(R.id.rbNotAtAll));
        rbSeveralDays.setOnClickListener(v -> rgAnswers.check(R.id.rbSeveralDays));
        rbMoreThanHalf.setOnClickListener(v -> rgAnswers.check(R.id.rbMoreThanHalf));
        rbNearlyEveryday.setOnClickListener(v -> rgAnswers.check(R.id.rbNearlyEveryday));
    }

    private void setupClickListeners() {
        btnPrevious.setOnClickListener(v -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                loadQuestion(currentQuestionIndex);
            }
        });

        btnNext.setOnClickListener(v -> {
            int selectedScore = getSelectedScore();

            if (selectedScore == -1) {
                ErrorHandler.showInfo(this, getString(R.string.error_select_answer));
                return;
            }

            answers.put(currentQuestionIndex, selectedScore);
            LogHelper.d("Screening", "Q" + (currentQuestionIndex + 1) + " answered: " + selectedScore);

            if (currentQuestionIndex < totalQuestions - 1) {
                currentQuestionIndex++;
                loadQuestion(currentQuestionIndex);
            } else {
                submitScreening();
            }
        });
    }

    private void loadQuestion(int index) {
        try {
            Phq9Question question = Phq9Questionnaire.getQuestion(index);

            if (question == null) {
                LogHelper.e("Screening", "Question not found: " + index);
                return;
            }

            tvQuestionNumber.setText(getString(R.string.question_number, index + 1, totalQuestions));
            tvQuestion.setText(question.getQuestionText());

            rgAnswers.clearCheck();

            if (answers.containsKey(index)) {
                int score = answers.get(index);
                switch (score) {
                    case 0:
                        rbNotAtAll.setChecked(true);
                        break;
                    case 1:
                        rbSeveralDays.setChecked(true);
                        break;
                    case 2:
                        rbMoreThanHalf.setChecked(true);
                        break;
                    case 3:
                        rbNearlyEveryday.setChecked(true);
                        break;
                }
            }

            btnPrevious.setEnabled(index > 0);
            btnNext.setText(index < totalQuestions - 1 ? getString(R.string.next) : getString(R.string.submit));

        } catch (Exception e) {
            LogHelper.e("Screening", "Error loading question", e);
        }
    }

    private int getSelectedScore() {
        int checkedId = rgAnswers.getCheckedRadioButtonId();

        if (checkedId == R.id.rbNotAtAll)
            return 0;
        if (checkedId == R.id.rbSeveralDays)
            return 1;
        if (checkedId == R.id.rbMoreThanHalf)
            return 2;
        if (checkedId == R.id.rbNearlyEveryday)
            return 3;

        return -1;
    }

    private void submitScreening() {
        try {
            int totalScore = 0;
            for (int score : answers.values()) {
                totalScore += score;
            }

            LogHelper.i("Screening", "Completed. Score: " + totalScore);

            // ===== SIMPLE FIX: Save the screening =====
            // Create simple JSON response
            String jsonResponse = "{\"screeningType\":\"PHQ-9\",\"score\":" + totalScore + "}";

            // Get patient name - use CHW's name for self-screening
            String patientName;
            if ("SELF".equals(patientId)) {
                // Get CHW's name from SharedPreferences
                SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
                String chwName = prefsHelper.getFullName();
                if (chwName != null && !chwName.isEmpty()) {
                    patientName = "Myself (" + chwName + ")";
                } else {
                    patientName = "Myself";
                }
            } else {
                patientName = "Patient";
            }

            saveCompletedScreening(patientId, patientName, totalScore, jsonResponse);

            Intent intent = new Intent(this, ResultsActivity.class);
            intent.putExtra("patientId", patientId);
            intent.putExtra("totalScore", totalScore);
            startActivity(intent);
            finish();

        } catch (Exception e) {
            ErrorHandler.handleError(this, "Screening", "Error submitting", e);
        }
    }

    private void saveCompletedScreening(String patientId, String patientName, int totalScore, String jsonResponse) {
        try {
            DashboardDataHelper dataHelper = new DashboardDataHelper(this);

            // Create JSON data for the screening
            String jsonData = String.format(
                    "{\"id\":\"SCR-%d\",\"patientId\":\"%s\",\"patientName\":\"%s\",\"score\":%d,\"responses\":%s}",
                    System.currentTimeMillis(),
                    patientId != null ? patientId : "self",
                    patientName != null ? patientName : "Self",
                    totalScore,
                    jsonResponse);

            long result = dataHelper.saveScreening(
                    patientId != null ? patientId : "self",
                    patientName != null ? patientName : "Self",
                    totalScore,
                    jsonData);

            if (result != -1) {
                LogHelper.i("Screening", "Screening saved successfully for: " + patientName);

                android.widget.Toast.makeText(this, "Screening completed and saved!",
                        android.widget.Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

            } else {
                LogHelper.e("Screening", "Failed to save screening for: " + patientName);
                android.widget.Toast.makeText(this, "Error saving screening",
                        android.widget.Toast.LENGTH_SHORT).show();
            }
            dataHelper.close();

        } catch (Exception e) {
            LogHelper.e("Screening", "Error saving screening", e);
            android.widget.Toast.makeText(this, "Error saving screening",
                    android.widget.Toast.LENGTH_SHORT).show();
        }
    }
}
