package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.utils.DashboardDataHelper;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Add Patient Activity
 * Creates a new FHIR Patient resource
 */
public class AddPatientActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etGender, etBirthDate, etCity, etPhone;
    private MaterialButton btnSavePatient, btnCancel;

    private FhirDatabaseHelper dbHelper;
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_add_patient);

            dbHelper = new FhirDatabaseHelper(this);
            gson = new Gson();

            // Setup header
            findViewById(R.id.btnBack).setOnClickListener(v -> finish());
            ((TextView)findViewById(R.id.tvHeaderTitle)).setText("Add New Patient");

            initViews();
            setupClickListeners();

            LogHelper.i("AddPatient", "AddPatientActivity initialized");

        } catch (Exception e) {
            ErrorHandler.handleError(this, "AddPatient", "Error initializing add patient", e);
        }
    }

    private void initViews() {
        etFullName = findViewById(R.id.etFullName);
        etGender = findViewById(R.id.etGender);
        etBirthDate = findViewById(R.id.etBirthDate);
        etCity = findViewById(R.id.etCity);
        etPhone = findViewById(R.id.etPhone);
        btnSavePatient = findViewById(R.id.btnSavePatient);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupClickListeners() {
        btnSavePatient.setOnClickListener(v -> savePatient());
        btnCancel.setOnClickListener(v -> finish());

        // Gender selection
        etGender.setFocusable(false);
        etGender.setClickable(true);
        etGender.setOnClickListener(v -> showGenderSelectionDialog());

        // Date selection
        etBirthDate.setFocusable(false);
        etBirthDate.setClickable(true);
        etBirthDate.setOnClickListener(v -> showDatePickerDialog());
    }

    private void showGenderSelectionDialog() {
        final String[] genders = {"Male", "Female", "Other"};
        new AlertDialog.Builder(this)
                .setTitle("Select Gender")
                .setItems(genders, (dialog, which) -> {
                    etGender.setText(genders[which]);
                })
                .show();
    }

    private void showDatePickerDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.custom_date_picker, null);
        Spinner spinnerDay = dialogView.findViewById(R.id.spinnerDay);
        Spinner spinnerMonth = dialogView.findViewById(R.id.spinnerMonth);
        Spinner spinnerYear = dialogView.findViewById(R.id.spinnerYear);
        Button btnSet = dialogView.findViewById(R.id.btnSetDate);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelDate);

        final Calendar c = Calendar.getInstance();
        int currentYear = c.get(Calendar.YEAR);
        
        // Setup Year Adapter (120 years ago to today)
        List<String> years = new ArrayList<>();
        for (int i = currentYear; i >= currentYear - 120; i--) {
            years.add(String.valueOf(i));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        // Setup Month Adapter
        String[] months = new DateFormatSymbols().getShortMonths();
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Setup Day Adapter (1-31)
        List<String> days = new ArrayList<>();
        for (int i = 1; i <= 31; i++) {
            days.add(String.valueOf(i));
        }
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(dayAdapter);

        // Pre-select current date if field is empty, or parsed date if exists
        String currentVal = etBirthDate.getText().toString();
        if (!currentVal.isEmpty()) {
            try {
                String[] parts = currentVal.split("-");
                if (parts.length == 3) {
                    int y = Integer.parseInt(parts[0]);
                    int m = Integer.parseInt(parts[1]) - 1; // 0-indexed
                    int d = Integer.parseInt(parts[2]);
                    
                    int yearPos = years.indexOf(String.valueOf(y));
                    if (yearPos != -1) spinnerYear.setSelection(yearPos);
                    
                    if (m >= 0 && m < 12) spinnerMonth.setSelection(m);
                    if (d >= 1 && d <= 31) spinnerDay.setSelection(d - 1);
                }
            } catch (Exception e) {}
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        btnSet.setOnClickListener(v -> {
            String selectedYear = (String) spinnerYear.getSelectedItem();
            int selectedMonth = spinnerMonth.getSelectedItemPosition() + 1; // 1-12
            String selectedDay = (String) spinnerDay.getSelectedItem();
            
            // Basic validation for days in month
            int day = Integer.parseInt(selectedDay);
            int year = Integer.parseInt(selectedYear);
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, selectedMonth - 1);
            int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            
            if (day > maxDay) {
                day = maxDay; // Auto-correct
            }
            
            String date = String.format(Locale.getDefault(), "%s-%02d-%02d", selectedYear, selectedMonth, day);
            etBirthDate.setText(date);
            dialog.dismiss();
        });
        
        dialog.show();
    }

    private void savePatient() {
        try {
            // Get input values
            String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
            String gender = etGender.getText() != null ? etGender.getText().toString().trim().toLowerCase() : "";
            String birthDate = etBirthDate.getText() != null ? etBirthDate.getText().toString().trim() : "";
            String city = etCity.getText() != null ? etCity.getText().toString().trim() : "";
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

            // Validate required fields
            if (fullName.isEmpty()) {
                ErrorHandler.showInfo(this, "Please enter patient name");
                etFullName.requestFocus();
                return;
            }

            if (gender.isEmpty()) {
                ErrorHandler.showInfo(this, "Please enter gender (male/female/other)");
                etGender.requestFocus();
                return;
            }

            // Normalize gender input
            if (gender.startsWith("m")) {
                gender = "male";
            } else if (gender.startsWith("f")) {
                gender = "female";
            } else if (!gender.equals("other")) {
                ErrorHandler.showInfo(this, "Gender must be: male, female, or other");
                etGender.requestFocus();
                return;
            }

            // Validate birthdate if provided
            if (!birthDate.isEmpty()) {
                try {
                    // Parse birthdate (expected format: YYYY-MM-DD)
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    sdf.setLenient(false);
                    Date birth = sdf.parse(birthDate);
                    Date today = new Date();

                    if (birth == null) {
                        ErrorHandler.showInfo(this, "Invalid birthdate format. Use: YYYY-MM-DD (e.g., 1990-05-15)");
                        etBirthDate.requestFocus();
                        return;
                    }

                    // Check if birthdate is in the future
                    if (birth.after(today)) {
                        ErrorHandler.showInfo(this, "Birthdate cannot be in the future");
                        etBirthDate.requestFocus();
                        return;
                    }

                    // Calculate age
                    long ageInMillis = today.getTime() - birth.getTime();
                    long ageInYears = ageInMillis / (1000L * 60 * 60 * 24 * 365);

                    // Check if age is reasonable (not negative and not too old)
                    if (ageInYears < 0) {
                        ErrorHandler.showInfo(this, "Invalid birthdate: results in negative age");
                        etBirthDate.requestFocus();
                        return;
                    }

                    if (ageInYears > 150) {
                        ErrorHandler.showInfo(this, "Invalid birthdate: age cannot exceed 150 years");
                        etBirthDate.requestFocus();
                        return;
                    }

                } catch (Exception e) {
                    ErrorHandler.showInfo(this, "Invalid birthdate format. Use: YYYY-MM-DD (e.g., 1990-05-15)");
                    etBirthDate.requestFocus();
                    return;
                }
            }


            // Generate FHIR Patient ID
            String fhirId = "PAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            // Create JSON representation (simplified)
            String jsonData = String.format(
                    "{\"id\":\"%s\",\"name\":\"%s\",\"gender\":\"%s\",\"birthDate\":\"%s\",\"city\":\"%s\",\"phone\":\"%s\"}",
                    fhirId, fullName, gender, birthDate, city, phone
            );

            // Save to database
            long result = dbHelper.insertPatient(fhirId, fullName, gender, birthDate, city, phone, jsonData);

            if (result != -1) {
                LogHelper.i("AddPatient", "Patient created successfully: " + fhirId);
                ErrorHandler.showSuccess(this, getString(R.string.success_patient_created));

                // Return to patient list
                finish();
            } else {
                ErrorHandler.showInfo(this, getString(R.string.error_database));
            }

        } catch (Exception e) {
            ErrorHandler.handleError(this, "AddPatient", "Error saving patient", e);
        }
    }
}
