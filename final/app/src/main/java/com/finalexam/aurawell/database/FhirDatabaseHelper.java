package com.finalexam.aurawell.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.finalexam.aurawell.utils.LogHelper;

/**
 * Database helper for local storage of FHIR resources (offline support)
 * Stores patients, screenings, referrals, and sync queue
 */
public class FhirDatabaseHelper extends SQLiteOpenHelper {
    
    private static final String DATABASE_NAME = "AuraWellFhir.db";
    private static final int DATABASE_VERSION = 1;
    
    // Tables
    public static final String TABLE_PATIENTS = "patients";
    public static final String COL_PATIENT_NAME = "name";
    public static final String COL_PATIENT_GENDER = "gender";
    public static final String COL_PATIENT_BIRTH_DATE = "birth_date";
    public static final String COL_PATIENT_CITY = "city";
    public static final String COL_PATIENT_PHONE = "phone";
    
    // Screenings table (QuestionnaireResponse)
    public static final String COL_SCREENING_PATIENT_ID = "patient_fhir_id";
    public static final String COL_SCREENING_SCORE = "total_score";
    public static final String COL_SCREENING_DATE = "screening_date";
    
    // Referrals table (ServiceRequest)
    public static final String COL_REFERRAL_PATIENT_ID = "patient_fhir_id";
    public static final String COL_REFERRAL_STATUS = "status";
    public static final String COL_REFERRAL_PRIORITY = "priority";
    public static final String COL_REFERRAL_CODE = "code_text";
    
    // Sync queue
    public static final String COL_SYNC_RESOURCE_TYPE = "resource_type";
    public static final String COL_SYNC_RESOURCE_ID = "resource_id";
    public static final String COL_SYNC_OPERATION = "operation";
    public static final String COL_SYNC_ATTEMPTS = "attempts";
    
    // Sync queue aliases (for backward compatibility)
    public static final String COL_RESOURCE_TYPE = COL_SYNC_RESOURCE_TYPE;
    public static final String COL_OPERATION = COL_SYNC_OPERATION;
    
    // Common columns (used across all tables)
    public static final String COL_ID = "id";
    public static final String COL_FHIR_ID = "fhir_id";
    public static final String COL_JSON_DATA = "json_data";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_SYNCED = "synced";
    
    // Additional table constants
    public static final String TABLE_SCREENINGS = "screenings";
    public static final String TABLE_OBSERVATIONS = "observations";
    public static final String TABLE_CONDITIONS = "conditions";
    public static final String TABLE_REFERRALS = "referrals";
    public static final String TABLE_SYNC_QUEUE = "sync_queue";
    
    public FhirDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            // Patients table
            db.execSQL("CREATE TABLE " + TABLE_PATIENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FHIR_ID + " TEXT UNIQUE, " +
                COL_PATIENT_NAME + " TEXT, " +
                COL_PATIENT_GENDER + " TEXT, " +
                COL_PATIENT_BIRTH_DATE + " TEXT, " +
                COL_PATIENT_CITY + " TEXT, " +
                COL_PATIENT_PHONE + " TEXT, " +
                COL_JSON_DATA + " TEXT, " +
                COL_CREATED_AT + " INTEGER, " +
                COL_SYNCED + " INTEGER DEFAULT 0)");
            
            // Screenings table
            db.execSQL("CREATE TABLE " + TABLE_SCREENINGS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FHIR_ID + " TEXT UNIQUE, " +
                COL_SCREENING_PATIENT_ID + " TEXT, " +
                COL_SCREENING_SCORE + " INTEGER, " +
                COL_SCREENING_DATE + " TEXT, " +
                COL_JSON_DATA + " TEXT, " +
                COL_CREATED_AT + " INTEGER, " +
                COL_SYNCED + " INTEGER DEFAULT 0)");
            
            // Observations table
            db.execSQL("CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FHIR_ID + " TEXT UNIQUE, " +
                COL_SCREENING_PATIENT_ID + " TEXT, " +
                COL_SCREENING_SCORE + " INTEGER, " +
                COL_JSON_DATA + " TEXT, " +
                COL_CREATED_AT + " INTEGER, " +
                COL_SYNCED + " INTEGER DEFAULT 0)");
            
            // Conditions table
            db.execSQL("CREATE TABLE " + TABLE_CONDITIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FHIR_ID + " TEXT UNIQUE, " +
                COL_SCREENING_PATIENT_ID + " TEXT, " +
                COL_JSON_DATA + " TEXT, " +
                COL_CREATED_AT + " INTEGER, " +
                COL_SYNCED + " INTEGER DEFAULT 0)");
            
            // Referrals table
            db.execSQL("CREATE TABLE " + TABLE_REFERRALS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FHIR_ID + " TEXT UNIQUE, " +
                COL_REFERRAL_PATIENT_ID + " TEXT, " +
                COL_REFERRAL_STATUS + " TEXT, " +
                COL_REFERRAL_PRIORITY + " TEXT, " +
                COL_REFERRAL_CODE + " TEXT, " +
                COL_JSON_DATA + " TEXT, " +
                COL_CREATED_AT + " INTEGER, " +
                COL_SYNCED + " INTEGER DEFAULT 0)");
            
            // Sync queue table
            db.execSQL("CREATE TABLE " + TABLE_SYNC_QUEUE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SYNC_RESOURCE_TYPE + " TEXT, " +
                COL_SYNC_RESOURCE_ID + " TEXT, " +
                COL_SYNC_OPERATION + " TEXT, " +
                COL_JSON_DATA + " TEXT, " +
                COL_SYNC_ATTEMPTS + " INTEGER DEFAULT 0, " +
                COL_CREATED_AT + " INTEGER)");
            
            LogHelper.i("Database", "Database created successfully");
        } catch (Exception e) {
            LogHelper.e("Database", "Error creating database", e);
        }
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCREENINGS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONDITIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_REFERRALS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SYNC_QUEUE);
            onCreate(db);
            LogHelper.i("Database", "Database upgraded from v" + oldVersion + " to v" + newVersion);
        } catch (Exception e) {
            LogHelper.e("Database", "Error upgrading database", e);
        }
    }
    
    // Helper methods for patient operations
    public long insertPatient(String fhirId, String name, String gender, String birthDate, 
                             String city, String phone, String jsonData) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_FHIR_ID, fhirId);
            values.put(COL_PATIENT_NAME, name);
            values.put(COL_PATIENT_GENDER, gender);
            values.put(COL_PATIENT_BIRTH_DATE, birthDate);
            values.put(COL_PATIENT_CITY, city);
            values.put(COL_PATIENT_PHONE, phone);
            values.put(COL_JSON_DATA, jsonData);
            values.put(COL_CREATED_AT, System.currentTimeMillis());
            values.put(COL_SYNCED, 0);
            
            long result = db.insert(TABLE_PATIENTS, null, values);
            LogHelper.logDatabaseOperation(TABLE_PATIENTS, "INSERT", result != -1);
            return result;
        } catch (Exception e) {
            LogHelper.e("Database", "Error inserting patient", e);
            return -1;
        }
    }
    
    // Get all patients
    public Cursor getAllPatients() {
        try {
            SQLiteDatabase db = getReadableDatabase();
            return db.query(TABLE_PATIENTS, null, null, null, null, null, 
                COL_CREATED_AT + " DESC");
        } catch (Exception e) {
            LogHelper.e("Database", "Error getting patients", e);
            return null;
        }
    }
    
    // Search patients by name
    public Cursor searchPatients(String searchQuery) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            String selection = COL_PATIENT_NAME + " LIKE ?";
            String[] selectionArgs = {"%" + searchQuery + "%"};
            return db.query(TABLE_PATIENTS, null, selection, selectionArgs, null, null, 
                COL_PATIENT_NAME + " ASC");
        } catch (Exception e) {
            LogHelper.e("Database", "Error searching patients", e);
            return null;
        }
    }
    
    // Get analytics counts
    public int getTotalPatients() {
        return getCount(TABLE_PATIENTS);
    }
    
    public int getTotalScreenings() {
        return getCount(TABLE_SCREENINGS);
    }
    
    public int getPendingReferrals() {
        try {
            SQLiteDatabase db = getReadableDatabase();
            String selection = COL_REFERRAL_STATUS + " = ?";
            String[] selectionArgs = {"active"};
            Cursor cursor = db.query(TABLE_REFERRALS, null, selection, selectionArgs, 
                null, null, null);
            int count = cursor != null ? cursor.getCount() : 0;
            if (cursor != null) cursor.close();
            return count;
        } catch (Exception e) {
            LogHelper.e("Database", "Error getting pending referrals", e);
            return 0;
        }
    }
    
    public int getPendingSyncItems() {
        return getCount(TABLE_SYNC_QUEUE);
    }
    
    private int getCount(String tableName) {
        try {
            SQLiteDatabase db = getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + tableName, null);
            int count = 0;
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
                cursor.close();
            }
            return count;
        } catch (Exception e) {
            LogHelper.e("Database", "Error getting count for " + tableName, e);
            return 0;
        }
    }
    
    // Add to sync queue
    public long addToSyncQueue(String resourceType, String resourceId, String operation, String jsonData) {
        try {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_SYNC_RESOURCE_TYPE, resourceType);
            values.put(COL_SYNC_RESOURCE_ID, resourceId);
            values.put(COL_SYNC_OPERATION, operation);
            values.put(COL_JSON_DATA, jsonData);
            values.put(COL_SYNC_ATTEMPTS, 0);
            values.put(COL_CREATED_AT, System.currentTimeMillis());
            
            long result = db.insert(TABLE_SYNC_QUEUE, null, values);
            LogHelper.logSyncOperation("Queued", getPendingSyncItems());
            return result;
        } catch (Exception e) {
            LogHelper.e("Database", "Error adding to sync queue", e);
            return -1;
        }
    }
}
