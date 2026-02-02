package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.adapter.ScreeningHistoryAdapter;
import com.finalexam.aurawell.database.DatabaseQueryHelper;
import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.model.ScreeningHistory;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScreeningHistoryActivity extends AppCompatActivity {
    
    private android.widget.EditText etSearch;
    private android.widget.ImageButton btnSearch;
    private RecyclerView rvHistory;
    private ScreeningHistoryAdapter adapter;
    private FhirDatabaseHelper dbHelper;
    private DatabaseQueryHelper queryHelper;
    private Spinner spinnerSort;
    private List<ScreeningHistory> allScreenings = new ArrayList<>();
    private String currentQuery = "";
    private int currentSortPos = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_screening_history);
            
            // Setup header
            try {
                findViewById(R.id.btnBack).setOnClickListener(v -> finish());
                ((TextView)findViewById(R.id.tvHeaderTitle)).setText("Screening History");
            } catch (Exception ignored) {}
            
            dbHelper = new FhirDatabaseHelper(this);
            queryHelper = new DatabaseQueryHelper(this);
            
            initViews();
            loadHistory("");
            
            LogHelper.i("History", "ScreeningHistoryActivity initialized");
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "History", "Error initializing history", e);
        }
    }
    
    private void initViews() {
        rvHistory = findViewById(R.id.rvScreeningHistory);
        etSearch = findViewById(R.id.etSearchPatient);
        btnSearch = findViewById(R.id.btnSearch);
        spinnerSort = findViewById(R.id.spinnerSort);
        
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new ScreeningHistoryAdapter(allScreenings, screening -> {
            // Navigate to results detail
            Intent intent = new Intent(this, ResultsActivity.class);
            intent.putExtra("totalScore", screening.getTotalScore());
            intent.putExtra("patientId", screening.getPatientId());
            startActivity(intent);
        });
        
        rvHistory.setAdapter(adapter);
        
        // Setup Spinner
        String[] sortOptions = {"Newest First", "Oldest First", "Patient Name (A-Z)", "Score (High to Low)", "Score (Low to High)", "Birth Date (Oldest to Youngest)"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);
        
        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSortPos = position;
                sortAndDisplay();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        // Search listeners
        btnSearch.setOnClickListener(v -> {
            currentQuery = etSearch.getText().toString().trim();
            loadHistory(currentQuery);
        });
        
        // Real-time search
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString().trim();
                loadHistory(currentQuery);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
        
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                currentQuery = etSearch.getText().toString().trim();
                loadHistory(currentQuery);
                return true;
            }
            return false;
        });
    }

    private void sortAndDisplay() {
        if (allScreenings.isEmpty()) return;
        
        switch (currentSortPos) {
            case 0: // Newest
                Collections.sort(allScreenings, (s1, s2) -> Long.compare(s2.getTimestamp(), s1.getTimestamp()));
                break;
            case 1: // Oldest
                Collections.sort(allScreenings, (s1, s2) -> Long.compare(s1.getTimestamp(), s2.getTimestamp()));
                break;
            case 2: // Name A-Z
                Collections.sort(allScreenings, (s1, s2) -> s1.getPatientName().compareToIgnoreCase(s2.getPatientName()));
                break;
            case 3: // Score High-Low
                Collections.sort(allScreenings, (s1, s2) -> Integer.compare(s2.getTotalScore(), s1.getTotalScore()));
                break;
            case 4: // Score Low-High
                Collections.sort(allScreenings, (s1, s2) -> Integer.compare(s1.getTotalScore(), s2.getTotalScore()));
                break;
            case 5: // Birth Date
                Collections.sort(allScreenings, (s1, s2) -> {
                    String b1 = s1.getBirthDate() != null ? s1.getBirthDate() : "";
                    String b2 = s2.getBirthDate() != null ? s2.getBirthDate() : "";
                    return b1.compareTo(b2);
                });
                break;
        }
        adapter.notifyDataSetChanged();
    }

    private void loadHistory(String filterQuery) {
        try {
            allScreenings.clear();
            
            // Get CHW name for self-screenings
            com.finalexam.aurawell.utils.SharedPreferencesHelper prefs = new com.finalexam.aurawell.utils.SharedPreferencesHelper(this);
            String chwName = prefs.getFullName();
            if (chwName == null || chwName.isEmpty()) chwName = "Myself";
            else chwName = "Myself (" + chwName + ")";

            // 1. Load All Patients into Map (ID -> Object with Name and DOB) for efficient lookup
            class PatientSnippet { String name; String dob; }
            java.util.Map<String, PatientSnippet> patientMap = new java.util.HashMap<>();
            Cursor patientCursor = queryHelper.getAllPatients();
            if (patientCursor != null && patientCursor.moveToFirst()) {
                int idIndex = patientCursor.getColumnIndex(FhirDatabaseHelper.COL_FHIR_ID);
                int nameIndex = patientCursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_NAME);
                int dobIndex = patientCursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_BIRTH_DATE);
                
                do {
                    String id = patientCursor.getString(idIndex);
                    PatientSnippet ps = new PatientSnippet();
                    ps.name = patientCursor.getString(nameIndex);
                    ps.dob = patientCursor.getString(dobIndex);
                    patientMap.put(id, ps);
                } while (patientCursor.moveToNext());
                patientCursor.close();
            }
            
            // 2. Load All Screenings - Use Correct Table
            Cursor screenCursor = queryHelper.getAllScreenings();
            if (screenCursor != null && screenCursor.moveToFirst()) {
                int idIndex = screenCursor.getColumnIndex(FhirDatabaseHelper.COL_FHIR_ID);
                int patIdIndex = screenCursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_PATIENT_ID);
                int scoreIndex = screenCursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_SCORE);
                int dateIndex = screenCursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_DATE);
                int createdAtIndex = screenCursor.getColumnIndex(FhirDatabaseHelper.COL_CREATED_AT);
                
                String queryLower = filterQuery.toLowerCase(Locale.getDefault());
                
                do {
                    String patientId = screenCursor.getString(patIdIndex);
                    String patientName;
                    String birthDate = "";
                    
                    if (patientId != null && (patientId.equalsIgnoreCase("self") || patientId.equalsIgnoreCase("myself"))) {
                        patientName = chwName;
                        // For CHW, birthdate might be in prefs but we'll leave it empty for now or use a placeholder
                        birthDate = "1990-01-01"; // Placeholder or could fetch from user profile if exists
                    } else {
                        PatientSnippet ps = patientMap.get(patientId);
                        if (ps != null) {
                            patientName = ps.name;
                            birthDate = ps.dob;
                        } else {
                            patientName = null;
                        }
                    }
                    
                    // If patient name not found (deleted patient?), default to ID or Unknown
                    if (patientName == null) patientName = "Unknown Patient (" + patientId + ")";
                    
                    // Filter: if query empty OR name matches
                    if (filterQuery.isEmpty() || patientName.toLowerCase(Locale.getDefault()).contains(queryLower)) {
                        String id = screenCursor.getString(idIndex);
                        int score = screenCursor.getInt(scoreIndex);
                        String date = screenCursor.getString(dateIndex);
                        long createdAt = screenCursor.getLong(createdAtIndex);
                        String severity = ScreeningHistory.getSeverityFromScore(score);
                        
                        ScreeningHistory history = new ScreeningHistory(
                            id, patientId, patientName, score, severity, date, birthDate, createdAt
                        );
                        allScreenings.add(history);
                    }
                } while (screenCursor.moveToNext());
                screenCursor.close();
            }
            
            // Apply sorting
            sortAndDisplay();
            
            adapter.updateList(allScreenings);
            
            if (allScreenings.isEmpty() && !filterQuery.isEmpty()) {
                android.widget.Toast.makeText(this, "No screenings found for '" + filterQuery + "'", 
                    android.widget.Toast.LENGTH_SHORT).show();
            }
            
            LogHelper.i("History", "Loaded " + allScreenings.size() + " screenings for query: " + filterQuery);
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "History", "Error loading history", e);
        }
    }
}
