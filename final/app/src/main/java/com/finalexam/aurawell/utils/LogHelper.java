package com.finalexam.aurawell.utils;

import android.util.Log;

/**
 * Centralized logging utility for AuraWell app.
 * Provides consistent logging across the application with configurable log levels.
 * In production, sensitive information should not be logged.
 */
public class LogHelper {
    
    private static final String TAG_PREFIX = "AuraWell_";
    private static final boolean DEBUG_MODE = true; // Set to false in production
    
    /**
     * Log debug message
     */
    public static void d(String tag, String message) {
        if (DEBUG_MODE) {
            Log.d(TAG_PREFIX + tag, message);
        }
    }
    
    /**
     * Log info message
     */
    public static void i(String tag, String message) {
        if (DEBUG_MODE) {
            Log.i(TAG_PREFIX + tag, message);
        }
    }
    
    /**
     * Log warning message
     */
    public static void w(String tag, String message) {
        Log.w(TAG_PREFIX + tag, message);
    }
    
    /**
     * Log error message
     */
    public static void e(String tag, String message) {
        Log.e(TAG_PREFIX + tag, message);
    }
    
    /**
     * Log error message with exception
     */
    public static void e(String tag, String message, Throwable throwable) {
        Log.e(TAG_PREFIX + tag, message, throwable);
    }
    
    /**
     * Log FHIR resource creation
     */
    public static void logFhirOperation(String resourceType, String operation, String resourceId) {
        d("FHIR", String.format("%s %s - ID: %s", operation, resourceType, resourceId));
    }
    
    /**
     * Log network operation
     */
    public static void logNetworkOperation(String endpoint, String method, boolean success) {
        d("Network", String.format("%s %s - Success: %b", method, endpoint, success));
    }
    
    /**
     * Log database operation
     */
    public static void logDatabaseOperation(String table, String operation, boolean success) {
        d("Database", String.format("%s on %s - Success: %b", operation, table, success));
    }
    
    /**
     * Log sync operation
     */
    public static void logSyncOperation(String status, int pendingItems) {
        d("Sync", String.format("Sync status: %s - Pending: %d items", status, pendingItems));
    }
}
