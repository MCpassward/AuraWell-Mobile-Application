package com.finalexam.aurawell.utils;

import android.content.Context;

import com.finalexam.aurawell.database.FhirDatabaseHelper;

public class DummyDataGenerator {
    
    private final Context context;
    private final FhirDatabaseHelper dbHelper;
    
    public DummyDataGenerator(Context context) {
        this.context = context;
        this.dbHelper = new FhirDatabaseHelper(context);
    }
    
    public boolean dataExists() {
        // Check if we already have data
        return dbHelper.getAllPatients().getCount() > 0;
    }
    
    public void generateAllData() {
        LogHelper.i("DummyData", "Starting dummy data generation - 5 patients...");
        
        // Create 5 patients - simple version without screenings for now
        createPatient("PAT-001", "Uwase Marie", "female", "1990-03-15", "Kigali", "+250788123456");
        createPatient("PAT-002", "Mugisha Jean", "male", "1985-07-22", "Musanze", "+250788234567");
        createPatient("PAT-003", "Mukamana Alice", "female", "1995-11-08", "Huye", "+250788345678");
        createPatient("PAT-004", "Ntare Patrick", "male", "1988-05-30", "Rubavu", "+250788456789");
        createPatient("PAT-005", "Ingabire Grace", "female", "1992-09-12", "Nyanza", "+250788567890");
        
        LogHelper.i("DummyData", "Dummy data generation complete - 5 patients created!");
    }
    
    private void createPatient(String fhirId, String name, String gender, String birthDate, String city, String phone) {
        try {
            String jsonData = String.format(
                "{\"id\":\"%s\",\"name\":\"%s\",\"gender\":\"%s\",\"birthDate\":\"%s\",\"city\":\"%s\",\"phone\":\"%s\"}",
                fhirId, name, gender, birthDate, city, phone
            );
            
            long result = dbHelper.insertPatient(fhirId, name, gender, birthDate, city, phone, jsonData);
            
            if (result != -1) {
                LogHelper.i("DummyData", "✓ Created patient: " + name + " (" + fhirId + ")");
            } else {
                LogHelper.e("DummyData", "✗ Failed to create patient: " + name);
            }
        } catch (Exception e) {
            LogHelper.e("DummyData", "Error creating patient: " + name, e);
        }
    }
}
