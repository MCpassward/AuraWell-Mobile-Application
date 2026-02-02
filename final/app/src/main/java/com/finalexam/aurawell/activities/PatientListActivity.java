package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.SearchView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.adapter.PatientAdapter;
import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.model.PatientItem;
import com.finalexam.aurawell.utils.BottomNavigationHelper;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class PatientListActivity extends AppCompatActivity {
    
    private RecyclerView rvPatients;
    private PatientAdapter adapter;
    private SearchView searchView;
    private FloatingActionButton fabAddPatient;
    
    private FhirDatabaseHelper dbHelper;
    private List<PatientItem> patients;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_patient_list);
            
            dbHelper = new FhirDatabaseHelper(this);
            patients = new ArrayList<>();
            
            initViews();
            setupRecyclerView();
            setupSearch();
            loadPatients();
            
            // Setup bottom navigation
            BottomNavigationHelper.setupBottomNavigation(this);
            
            LogHelper.i("PatientList", "PatientListActivity initialized");
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "PatientList", "Error initializing patient list", e);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadPatients();
        // Refresh profile picture in bottom navigation
        com.finalexam.aurawell.utils.BottomNavigationHelper.refreshProfilePicture(this);
    }
    
    private void initViews() {
        try {
            findViewById(R.id.btnBack).setOnClickListener(v -> finish());
            ((android.widget.TextView)findViewById(R.id.tvHeaderTitle)).setText("Patients");
        } catch (Exception ignored) {}
        
        rvPatients = findViewById(R.id.rvPatients);
        searchView = findViewById(R.id.searchView);
        fabAddPatient = findViewById(R.id.fabAddPatient);
        
        fabAddPatient.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddPatientActivity.class);
            startActivity(intent);
        });
    }
    
    private void setupRecyclerView() {
        adapter = new PatientAdapter(patients, patient -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Patient: " + patient.getName())
                .setMessage("What would you like to do?")
                .setPositiveButton("New Screening", (dialog, which) -> {
                    Intent intent = new Intent(this, ScreeningQuestionnaireActivity.class);
                    intent.putExtra("patientId", patient.getFhirId());
                    startActivity(intent);
                })
                .setNegativeButton("View Details", (dialog, which) -> {
                    Intent intent = new Intent(this, PatientDetailActivity.class);
                    intent.putExtra("patientId", patient.getFhirId());
                    startActivity(intent);
                })
                .setNeutralButton("Cancel", null)
                .show();
        });
        
        rvPatients.setLayoutManager(new LinearLayoutManager(this));
        rvPatients.setAdapter(adapter);
    }
    
    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchPatients(query);
                return true;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    loadPatients();
                } else {
                    searchPatients(newText);
                }
                return true;
            }
        });
    }
    
    private void loadPatients() {
        try {
            patients.clear();
            
            Cursor cursor = dbHelper.getAllPatients();
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int idIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_FHIR_ID);
                    int nameIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_NAME);
                    int genderIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_GENDER);
                    int birthDateIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_BIRTH_DATE);
                    int cityIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_CITY);
                    int phoneIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_PHONE);
                    
                    if (idIndex >= 0 && nameIndex >= 0) {
                        PatientItem patient = new PatientItem(
                            cursor.getString(idIndex),
                            cursor.getString(nameIndex),
                            genderIndex >= 0 ? cursor.getString(genderIndex) : "",
                            birthDateIndex >= 0 ? cursor.getString(birthDateIndex) : "",
                            cityIndex >= 0 ? cursor.getString(cityIndex) : "",
                            phoneIndex >= 0 ? cursor.getString(phoneIndex) : ""
                        );
                        patients.add(patient);
                    }
                }
                cursor.close();
            }
            
            adapter.notifyDataSetChanged();
            LogHelper.i("PatientList", "Loaded " + patients.size() + " patients");
            
        } catch (Exception e) {
            LogHelper.e("PatientList", "Error loading patients", e);
        }
    }
    
    private void searchPatients(String query) {
        try {
            patients.clear();
            
            Cursor cursor = dbHelper.searchPatients(query);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int idIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_FHIR_ID);
                    int nameIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_NAME);
                    int genderIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_GENDER);
                    int birthDateIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_BIRTH_DATE);
                    int cityIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_CITY);
                    int phoneIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_PHONE);
                    
                    if (idIndex >= 0 && nameIndex >= 0) {
                        PatientItem patient = new PatientItem(
                            cursor.getString(idIndex),
                            cursor.getString(nameIndex),
                            genderIndex >= 0 ? cursor.getString(genderIndex) : "",
                            birthDateIndex >= 0 ? cursor.getString(birthDateIndex) : "",
                            cityIndex >= 0 ? cursor.getString(cityIndex) : "",
                            phoneIndex >= 0 ? cursor.getString(phoneIndex) : ""
                        );
                        patients.add(patient);
                    }
                }
                cursor.close();
            }
            
            adapter.notifyDataSetChanged();
            LogHelper.i("PatientList", "Search found " + patients.size() + " patients for: " + query);
            
        } catch (Exception e) {
            LogHelper.e("PatientList", "Error searching patients", e);
        }
    }
}

