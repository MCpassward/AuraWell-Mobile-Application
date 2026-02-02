package com.finalexam.aurawell.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.finalexam.aurawell.database.FhirDatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardDataHelper {

    private FhirDatabaseHelper dbHelper;
    private Context context;

    public DashboardDataHelper(Context context) {
        this.context = context;
        this.dbHelper = new FhirDatabaseHelper(context);
    }

    /**
     * Save a new screening/observation to the database
     */
    public long saveScreening(String patientId, String patientName, int score, String jsonData) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            String screeningId = "SCR-" + System.currentTimeMillis();
            values.put(FhirDatabaseHelper.COL_FHIR_ID, screeningId);
            values.put(FhirDatabaseHelper.COL_SCREENING_PATIENT_ID, patientId);
            values.put(FhirDatabaseHelper.COL_SCREENING_SCORE, score);
            values.put(FhirDatabaseHelper.COL_SCREENING_DATE, new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
            values.put(FhirDatabaseHelper.COL_JSON_DATA, jsonData);
            values.put(FhirDatabaseHelper.COL_CREATED_AT, System.currentTimeMillis());
            values.put(FhirDatabaseHelper.COL_SYNCED, 0);

            // Save to screenings table
            long result = db.insert(FhirDatabaseHelper.TABLE_SCREENINGS, null, values);

            // Also save to observations table for compatibility
            ContentValues obsValues = new ContentValues();
            obsValues.put(FhirDatabaseHelper.COL_FHIR_ID, screeningId);
            obsValues.put(FhirDatabaseHelper.COL_SCREENING_PATIENT_ID, patientId);
            obsValues.put(FhirDatabaseHelper.COL_SCREENING_SCORE, score);
            obsValues.put(FhirDatabaseHelper.COL_JSON_DATA, jsonData);
            obsValues.put(FhirDatabaseHelper.COL_CREATED_AT, System.currentTimeMillis());
            obsValues.put(FhirDatabaseHelper.COL_SYNCED, 0);
            db.insert(FhirDatabaseHelper.TABLE_OBSERVATIONS, null, obsValues);

            LogHelper.i("DashboardData", "Screening saved for patient: " + patientName +
                    ", score: " + score + ", result: " + result);

            return result;

        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error saving screening", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }


    public long savePatient(String name, String gender, String birthDate,
                            String city, String phone, String jsonData) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            String patientId = "PAT-" + System.currentTimeMillis();
            values.put(FhirDatabaseHelper.COL_FHIR_ID, patientId);
            values.put(FhirDatabaseHelper.COL_PATIENT_NAME, name);
            values.put(FhirDatabaseHelper.COL_PATIENT_GENDER, gender);
            values.put(FhirDatabaseHelper.COL_PATIENT_BIRTH_DATE, birthDate);
            values.put(FhirDatabaseHelper.COL_PATIENT_CITY, city);
            values.put(FhirDatabaseHelper.COL_PATIENT_PHONE, phone);
            values.put(FhirDatabaseHelper.COL_JSON_DATA, jsonData);
            values.put(FhirDatabaseHelper.COL_CREATED_AT, System.currentTimeMillis());
            values.put(FhirDatabaseHelper.COL_SYNCED, 0);

            long result = db.insert(FhirDatabaseHelper.TABLE_PATIENTS, null, values);

            LogHelper.i("DashboardData", "Patient saved: " + name + ", ID: " + patientId);

            return result;

        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error saving patient", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }


    public long saveReferral(String patientId, String status, String priority,
                             String code, String jsonData) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(FhirDatabaseHelper.COL_FHIR_ID, "REF-" + System.currentTimeMillis());
            values.put(FhirDatabaseHelper.COL_REFERRAL_PATIENT_ID, patientId);
            values.put(FhirDatabaseHelper.COL_REFERRAL_STATUS, status);
            values.put(FhirDatabaseHelper.COL_REFERRAL_PRIORITY, priority);
            values.put(FhirDatabaseHelper.COL_REFERRAL_CODE, code);
            values.put(FhirDatabaseHelper.COL_JSON_DATA, jsonData);
            values.put(FhirDatabaseHelper.COL_CREATED_AT, System.currentTimeMillis());
            values.put(FhirDatabaseHelper.COL_SYNCED, 0);

            long result = db.insert(FhirDatabaseHelper.TABLE_REFERRALS, null, values);

            LogHelper.i("DashboardData", "Referral saved for patient: " + patientId);

            return result;

        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error saving referral", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }


    public int getTotalScreenings() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();


            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_SCREENINGS,
                    null
            );

            int count = 0;
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
                cursor.close();
            }


            if (count == 0) {
                cursor = db.rawQuery(
                        "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_OBSERVATIONS,
                        null
                );
                if (cursor != null && cursor.moveToFirst()) {
                    count = cursor.getInt(0);
                    cursor.close();
                }
            }

            return count;

        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error getting total screenings", e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }


    public int getTotalPatients() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_PATIENTS,
                    null
            );
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error getting total patients", e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }


    public int getTotalReferrals() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_REFERRALS,
                    null
            );
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error getting total referrals", e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }


    public int getTodayScreenings() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();


            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());


            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_SCREENINGS +
                            " WHERE date(" + FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?",
                    new String[]{today}
            );

            int count = 0;
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
                cursor.close();
            }


            if (count == 0) {
                cursor = db.rawQuery(
                        "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_OBSERVATIONS +
                                " WHERE date(" + FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?",
                        new String[]{today}
                );

                if (cursor != null && cursor.moveToFirst()) {
                    count = cursor.getInt(0);
                    cursor.close();
                }
            }

            return count;

        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error getting today's screenings", e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }


    public int getTodayPatients() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();


            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());

            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_PATIENTS +
                            " WHERE date(" + FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?",
                    new String[]{today}
            );

            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error getting today's patients", e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }


    public int getTodayReferrals() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();


            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());

            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_REFERRALS +
                            " WHERE date(" + FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?",
                    new String[]{today}
            );

            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error getting today's referrals", e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }


    public Cursor getRecentScreenings(int limit) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getReadableDatabase();


            Cursor cursor = db.query(
                    FhirDatabaseHelper.TABLE_SCREENINGS,
                    null,
                    null,
                    null,
                    null,
                    null,
                    FhirDatabaseHelper.COL_CREATED_AT + " DESC",
                    String.valueOf(limit)
            );


            if (cursor == null || cursor.getCount() == 0) {
                if (cursor != null) cursor.close();
                cursor = db.query(
                        FhirDatabaseHelper.TABLE_OBSERVATIONS,
                        null,
                        null,
                        null,
                        null,
                        null,
                        FhirDatabaseHelper.COL_CREATED_AT + " DESC",
                        String.valueOf(limit)
                );
            }

            return cursor;

        } catch (Exception e) {
            LogHelper.e("DashboardData", "Error getting recent screenings", e);
            return null;
        }
    }


    public void close() {
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}