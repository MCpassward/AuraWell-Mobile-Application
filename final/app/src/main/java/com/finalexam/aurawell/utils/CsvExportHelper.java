package com.finalexam.aurawell.utils;

import android.content.Context;
import android.database.Cursor;
import android.os.Build;
import android.os.Environment;

import com.finalexam.aurawell.database.DatabaseQueryHelper;
import com.finalexam.aurawell.database.FhirDatabaseHelper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Helper class for exporting screening results to CSV format
 */
public class CsvExportHelper {
    
    private Context context;
    private DatabaseQueryHelper queryHelper;
    
    public CsvExportHelper(Context context) {
        this.context = context;
        this.queryHelper = new DatabaseQueryHelper(context);
    }
    
    /**
     * Export all screening results to CSV file
     * @return File path if successful, null if failed
     */
    public String exportScreeningsToCsv() {
        try {
            // Get all observations (screenings)
            Cursor cursor = queryHelper.getAllObservations();
            
            if (cursor == null || cursor.getCount() == 0) {
                LogHelper.w("CsvExport", "No screenings found to export");
                return null;
            }
            
            // Create file name with timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String fileName = "AuraWell_Screenings_" + sdf.format(new Date()) + ".csv";
            
            // Get Downloads directory
            File downloadsDir = getDownloadsDirectory();
            if (downloadsDir == null) {
                LogHelper.e("CsvExport", "Could not access Downloads directory");
                return null;
            }
            
            File csvFile = new File(downloadsDir, fileName);
            
            // Write CSV file
            FileWriter writer = new FileWriter(csvFile);
            
            // Write CSV header
            writer.append("Screening ID,Patient ID,Patient Name,Score,Severity,Date,Time\n");
            
            // Write data rows
            if (cursor.moveToFirst()) {
                do {
                    try {
                        String screeningId = getStringFromCursor(cursor, FhirDatabaseHelper.COL_FHIR_ID);
                        String patientId = getStringFromCursor(cursor, FhirDatabaseHelper.COL_SCREENING_PATIENT_ID);
                        int score = getIntFromCursor(cursor, FhirDatabaseHelper.COL_SCREENING_SCORE);
                        long createdAt = getLongFromCursor(cursor, FhirDatabaseHelper.COL_CREATED_AT);
                        
                        // Get patient name
                        String patientName = getPatientName(patientId);
                        
                        // Determine severity
                        String severity = getSeverityFromScore(score);
                        
                        // Format date and time
                        Date date = new Date(createdAt);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                        String dateStr = dateFormat.format(date);
                        String timeStr = timeFormat.format(date);
                        
                        // Write row (escape commas in values)
                        writer.append(escapeCsvValue(screeningId)).append(",");
                        writer.append(escapeCsvValue(patientId != null ? patientId : "N/A")).append(",");
                        writer.append(escapeCsvValue(patientName)).append(",");
                        writer.append(String.valueOf(score)).append(",");
                        writer.append(escapeCsvValue(severity)).append(",");
                        writer.append(dateStr).append(",");
                        writer.append(timeStr).append("\n");
                        
                    } catch (Exception e) {
                        LogHelper.e("CsvExport", "Error processing screening row", e);
                    }
                } while (cursor.moveToNext());
            }
            
            writer.flush();
            writer.close();
            cursor.close();
            
            LogHelper.i("CsvExport", "CSV file exported successfully: " + csvFile.getAbsolutePath());
            return csvFile.getAbsolutePath();
            
        } catch (IOException e) {
            LogHelper.e("CsvExport", "Error exporting CSV", e);
            return null;
        } catch (Exception e) {
            LogHelper.e("CsvExport", "Unexpected error exporting CSV", e);
            return null;
        }
    }
    
    /**
     * Get patient name from patient ID
     */
    private String getPatientName(String patientId) {
        if (patientId == null || patientId.isEmpty() || patientId.equalsIgnoreCase("self") || patientId.equalsIgnoreCase("SELF")) {
            // Get CHW name for self-screenings
            SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(context);
            String chwName = prefsHelper.getFullName();
            if (chwName != null && !chwName.isEmpty()) {
                return "Myself (" + chwName + ")";
            }
            return "Myself";
        }
        
        try {
            Cursor patientCursor = queryHelper.getPatientById(patientId);
            if (patientCursor != null && patientCursor.moveToFirst()) {
                String name = getStringFromCursor(patientCursor, FhirDatabaseHelper.COL_PATIENT_NAME);
                patientCursor.close();
                if (name != null && !name.isEmpty()) {
                    return name;
                }
            }
        } catch (Exception e) {
            LogHelper.e("CsvExport", "Error getting patient name for ID: " + patientId, e);
        }
        
        return "Unknown Patient";
    }
    
    /**
     * Determine severity level from score
     */
    private String getSeverityFromScore(int score) {
        if (score <= 4) return "Minimal";
        if (score <= 9) return "Mild";
        if (score <= 14) return "Moderate";
        if (score <= 19) return "Moderately Severe";
        return "Severe";
    }
    
    /**
     * Escape CSV value (handle commas and quotes)
     */
    private String escapeCsvValue(String value) {
        if (value == null) return "";
        // If value contains comma, quote, or newline, wrap in quotes and escape quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    
    /**
     * Get Downloads directory (works for Android 10+)
     */
    private File getDownloadsDirectory() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ - use app-specific Downloads directory
            return context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        } else {
            // Android 9 and below - use public Downloads
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (downloadsDir != null && !downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }
            return downloadsDir;
        }
    }
    
    /**
     * Helper methods to safely get values from cursor
     */
    private String getStringFromCursor(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        if (index >= 0) {
            return cursor.getString(index);
        }
        return "";
    }
    
    private int getIntFromCursor(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        if (index >= 0) {
            return cursor.getInt(index);
        }
        return 0;
    }
    
    private long getLongFromCursor(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        if (index >= 0) {
            return cursor.getLong(index);
        }
        return 0;
    }
    
    /**
     * Close resources
     */
    public void close() {
        if (queryHelper != null) {
            queryHelper.close();
        }
    }
}

