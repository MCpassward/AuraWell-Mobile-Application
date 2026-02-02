package com.finalexam.aurawell.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * User Session Manager
 * Handles storing and retrieving logged-in user data
 */
public class UserSession {
    
    private static final String PREF_NAME = "AuraWellUserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_PHONE = "userPhone";
    private static final String KEY_CHW_LICENSE = "chwLicense";
    
    /**
     * Save user session after successful login/registration
     */
    public static void saveUserSession(Context context, String name, String email, String phone, String license) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_PHONE, phone);
        editor.putString(KEY_CHW_LICENSE, license);
        
        editor.apply();
        
        LogHelper.i("UserSession", "User session saved for: " + name);
    }
    
    /**
     * Check if user is logged in
     */
    public static boolean isLoggedIn(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Get logged-in user name
     */
    public static String getUserName(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_NAME, "CHW");
    }
    
    /**
     * Get logged-in user email
     */
    public static String getUserEmail(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_EMAIL, "not-logged-in@example.com");
    }
    
    /**
     * Get logged-in user phone
     */
    public static String getUserPhone(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_PHONE, "+250 XXX XXX XXX");
    }
    
    /**
     * Get CHW license number
     */
    public static String getCHWLicense(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_CHW_LICENSE, "CHW-000000");
    }
    
    /**
     * Clear user session (logout)
     */
    public static void clearSession(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
        LogHelper.i("UserSession", "User session cleared");
    }
}
