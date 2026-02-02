package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.finalexam.aurawell.utils.CsvExportHelper;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.google.android.material.button.MaterialButton;

public class ResultsActivity extends AppCompatActivity {
    
    private TextView tvScore, tvSeverity, tvDescription, tvRecommendations, tvActionRequired;
    private View scoreCircle;
    private MaterialButton btnCreateReferral, btnViewResources, btnDone, btnDownloadCSV;
    
    private int totalScore;
    private String patientId;
    private static final int REQUEST_WRITE_STORAGE_PERMISSION = 1001;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);
        
        // Get data from intent
        totalScore = getIntent().getIntExtra("totalScore", 0);
        patientId = getIntent().getStringExtra("patientId");
        
        // Setup header
        try {
            findViewById(R.id.btnBack).setOnClickListener(v -> finish());
            ((TextView)findViewById(R.id.tvHeaderTitle)).setText("Screening Results");
        } catch (Exception ignored) {}
        
        initViews();
        displayResults();
        setupButtons();
    }
    
    private void initViews() {
        tvScore = findViewById(R.id.tvScore);
        tvSeverity = findViewById(R.id.tvSeverity);
        tvDescription = findViewById(R.id.tvDescription);
        tvRecommendations = findViewById(R.id.tvRecommendations);
        tvActionRequired = findViewById(R.id.tvActionRequired); // New binding
        scoreCircle = findViewById(R.id.scoreCircle);
        
        btnCreateReferral = findViewById(R.id.btnCreateReferral);
        btnViewResources = findViewById(R.id.btnViewResources);
        btnDone = findViewById(R.id.btnDone);
        btnDownloadCSV = findViewById(R.id.btnDownloadCSV);
    }
    
    private void displayResults() {
        tvScore.setText(String.valueOf(totalScore));
        
        String severity;
        String actionRequired;
        int color;
        String recommendations;
        
        if (totalScore <= 4) {
            severity = "None/Minimal";
            actionRequired = "Provide general wellness tips";
            color = Color.parseColor("#00A651"); // Green
            recommendations = "• Maintain healthy sleep, diet, and exercise habits\n• Engage in social activities\n• Practice daily gratitude";
        } else if (totalScore <= 9) {
            severity = "Mild";
            actionRequired = "Watchful waiting; repeat screening";
            color = Color.parseColor("#FFEB3B"); // Yellow
            recommendations = "• Monitor symptoms for 2 weeks\n• Practice stress management\n• Re-screen at next visit";
        } else if (totalScore <= 14) {
            severity = "Moderate";
            actionRequired = "Referral recommended -> create CarePlan";
            color = Color.parseColor("#FF9800"); // Orange
            recommendations = "• Create a basic Care Plan\n• Consider referral to counseling\n• Schedule follow-up in 1 week";
        } else if (totalScore <= 19) {
            severity = "Moderately Severe";
            actionRequired = "Referral required -> create ServiceRequest";
            color = Color.parseColor("#FF5722"); // Deep Orange
            recommendations = "• Active referral to mental health specialist required\n• Create Service Request immediately\n• Involve family support";
        } else {
            severity = "Severe";
            actionRequired = "Immediate action -> contact supervisor";
            color = Color.parseColor("#F44336"); // Red
            recommendations = "• URGENT: Contact Supervisor or Crisis Line (114)\n• Do not leave patient alone if suicidal\n• Immediate transfer to hospital may be needed";
        }
        
        tvSeverity.setText(severity);
        tvDescription.setText(severity); // Reuse severity for short description in circle
        if (tvActionRequired != null) {
            tvActionRequired.setText(actionRequired);
        }
        tvRecommendations.setText(recommendations);
        
        // Color the circle
        GradientDrawable drawable = (GradientDrawable) scoreCircle.getBackground();
        drawable.setColor(color);
        
        LogHelper.i("Results", "Score: " + totalScore + " - " + severity);
    }
    
    private void setupButtons() {
        btnCreateReferral.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReferralActivity.class);
            intent.putExtra("patientId", patientId);
            intent.putExtra("screeningScore", totalScore);
            startActivity(intent);
        });
        
        btnViewResources.setOnClickListener(v -> {
            startActivity(new Intent(this, ResourcesActivity.class));
        });
        
        btnDownloadCSV.setOnClickListener(v -> {
            downloadScreeningsAsCsv();
        });
        
        btnDone.setOnClickListener(v -> {
            // Check if screening was for a patient
            if (patientId != null && !patientId.isEmpty()) {
                // Navigate to patient details
                Intent intent = new Intent(this, PatientDetailActivity.class);
                intent.putExtra("patientId", patientId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            } else {
                // Return to dashboard (self screening)
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
            finish();
        });
    }
    
    private void downloadScreeningsAsCsv() {
        // Check permissions for Android 9 and below
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) 
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 
                    REQUEST_WRITE_STORAGE_PERMISSION);
                return;
            }
        }
        
        // Export CSV
        performCsvExport();
    }
    
    private void performCsvExport() {
        try {
            // Show loading message
            Toast.makeText(this, "Exporting screening results...", Toast.LENGTH_SHORT).show();
            
            // Export to CSV
            CsvExportHelper csvHelper = new CsvExportHelper(this);
            String filePath = csvHelper.exportScreeningsToCsv();
            csvHelper.close();
            
            if (filePath != null) {
                // Success
                String fileName = filePath.substring(filePath.lastIndexOf("/") + 1);
                ErrorHandler.showSuccess(this, "CSV file downloaded successfully!\n\nFile: " + fileName + "\n\nLocation: Downloads folder");
                LogHelper.i("Results", "CSV exported to: " + filePath);
            } else {
                // Failed
                ErrorHandler.showInfo(this, "Failed to export CSV. Please try again.");
                LogHelper.e("Results", "CSV export failed");
            }
            
        } catch (Exception e) {
            LogHelper.e("Results", "Error exporting CSV", e);
            ErrorHandler.showInfo(this, "Error exporting CSV: " + e.getMessage());
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_WRITE_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, proceed with export
                performCsvExport();
            } else {
                // Permission denied
                ErrorHandler.showInfo(this, "Storage permission is required to download CSV files.");
            }
        }
    }
}

