package com.finalexam.aurawell.utils;

import android.content.Context;
import android.widget.Toast;

/**
 * Global error handler for AuraWell app.
 * Provides user-friendly error messages and centralized error handling logic.
 */
public class ErrorHandler {
    
    /**
     * Handle and display error to user
     */
    public static void handleError(Context context, String tag, String errorMessage, Exception exception) {
        try {
            // Log the error
            if (exception != null) {
                LogHelper.e(tag, errorMessage, exception);
            } else {
                LogHelper.e(tag, errorMessage);
            }
            
            // Show user-friendly message
            String userMessage = getUserFriendlyMessage(errorMessage, exception);
            Toast.makeText(context, userMessage, Toast.LENGTH_LONG).show();
            
        } catch (Exception e) {
            // Fallback error handling
            LogHelper.e("ErrorHandler", "Error in error handler", e);
        }
    }
    
    /**
     * Handle error without exception
     */
    public static void handleError(Context context, String tag, String errorMessage) {
        handleError(context, tag, errorMessage, null);
    }
    
    /**
     * Get user-friendly error message based on exception type
     */
    private static String getUserFriendlyMessage(String errorMessage, Exception exception) {
        if (exception == null) {
            return errorMessage;
        }
        
        String className = exception.getClass().getSimpleName();
        
        // Network errors
        if (className.contains("IOException") || className.contains("UnknownHostException")) {
            return "Network error. Please check your internet connection and try again.";
        }
        
        // JSON parsing errors
        if (className.contains("JsonSyntaxException") || className.contains("JsonParseException")) {
            return "Data format error. Please contact support.";
        }
        
        // SQL errors
        if (className.contains("SQLException")) {
            return "Database error. Please try again or restart the app.";
        }
        
        // Default
        return errorMessage + " Please try again.";
    }
    
    /**
     * Show success message
     */
    public static void showSuccess(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Show info message
     */
    public static void showInfo(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}
