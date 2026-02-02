package com.finalexam.aurawell.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.finalexam.aurawell.utils.LogHelper;

/**
 * Query helper wrapper for FhirDatabaseHelper
 * Provides convenient query methods for accessing database
 */
public class DatabaseQueryHelper {
    
    private FhirDatabaseHelper dbHelper;
    
    public DatabaseQueryHelper(Context context) {
        this.dbHelper = new FhirDatabaseHelper(context);
    }
    
    /**
     * Get all patients ordered by creation date (newest first)
     */
    public Cursor getAllPatients() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            return db.query(
                FhirDatabaseHelper.TABLE_PATIENTS,
                null,
                null,
                null,
                null,
                null,
                FhirDatabaseHelper.COL_CREATED_AT + " DESC"
            );
        } catch (Exception e) {
            LogHelper.e("DatabaseQuery", "Error getting all patients", e);
            return null;
        }
    }
    
    /**
     * Get all observations/screenings ordered by creation date (newest first)
     */
    public Cursor getAllObservations() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            return db.query(
                FhirDatabaseHelper.TABLE_OBSERVATIONS,
                null,
               null,
                null,
                null,
                null,
                FhirDatabaseHelper.COL_CREATED_AT + " DESC"
            );
        } catch (Exception e) {
            LogHelper.e("DatabaseQuery", "Error getting all observations", e);
            return null;
        }
    }
    
    /**
     * Get recent observations limited to specified count
     */
    public Cursor getRecentObservations(int limit) {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            return db.query(
                FhirDatabaseHelper.TABLE_OBSERVATIONS,
                null,
                null,
                null,
                null,
                null,
                FhirDatabaseHelper.COL_CREATED_AT + " DESC",
                String.valueOf(limit)
            );
        } catch (Exception e) {
            LogHelper.e("DatabaseQuery", "Error getting recent observations", e);
            return null;
        }
    }

    /**
     * Get all screenings ordered by creation date (newest first)
     */
    public Cursor getAllScreenings() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            return db.query(
                FhirDatabaseHelper.TABLE_SCREENINGS,
                null,
                null,
                null,
                null,
                null,
                FhirDatabaseHelper.COL_CREATED_AT + " DESC"
            );
        } catch (Exception e) {
            LogHelper.e("DatabaseQuery", "Error getting all screenings", e);
            return null;
        }
    }
    
    /**
     * Search patients by name
     */
    public Cursor searchPatients(String query) {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String selection = FhirDatabaseHelper.COL_PATIENT_NAME + " LIKE ?";
            String[] selectionArgs = {"%" + query + "%"};
            return db.query(
                FhirDatabaseHelper.TABLE_PATIENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                FhirDatabaseHelper.COL_CREATED_AT + " DESC"
            );
        } catch (Exception e) {
            LogHelper.e("DatabaseQuery", "Error searching patients", e);
            return null;
        }
    }
    
    /**
     * Get patient by ID
     */
    public Cursor getPatientById(String patientId) {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String selection = FhirDatabaseHelper.COL_FHIR_ID + " = ?";
            String[] selectionArgs = {patientId};
            return db.query(
                FhirDatabaseHelper.TABLE_PATIENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
            );
        } catch (Exception e) {
            LogHelper.e("DatabaseQuery", "Error getting patient by ID", e);
            return null;
        }
    }
    
    /**
     * Get observations for a specific patient
     */
    public Cursor getObservationsForPatient(String patientId) {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String selection = FhirDatabaseHelper.COL_SCREENING_PATIENT_ID + " = ?";
            String[] selectionArgs = {patientId};
            return db.query(
                FhirDatabaseHelper.TABLE_OBSERVATIONS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                FhirDatabaseHelper.COL_CREATED_AT + " DESC"
            );
        } catch (Exception e) {
            LogHelper.e("DatabaseQuery", "Error getting patient observations", e);
            return null;
        }
    }
    
    /**
     * Get count of all patients
     */
    public int getPatientsCount() {
        Cursor cursor = getAllPatients();
        if (cursor != null) {
            int count = cursor.getCount();
            cursor.close();
            return count;
        }
        return 0;
    }
    
    /**
     * Get count of all observations
     */
    public int getObservationsCount() {
        Cursor cursor = getAllObservations();
        if (cursor != null) {
            int count = cursor.getCount();
            cursor.close();
            return count;
        }
        return 0;
    }
    
    /**
     * Close database connection
     */
    public void close() {
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
    
    /**
     * Get the underlying FhirDatabaseHelper (for other operations)
     */
    public FhirDatabaseHelper getDbHelper() {
        return dbHelper;
    }
}
