package com.finalexam.aurawell.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPreferencesHelper {

    private static final String PREF_NAME = "AuraWellPrefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_PRACTITIONER_ID = "practitioner_id";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_FHIR_SERVER_URL = "fhir_server_url";
    private static final String KEY_LOCATION = "location";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_IS_FIRST_RUN = "is_first_run";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SharedPreferencesHelper(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.editor = prefs.edit();
    }

    public void saveUserSession(int userId, String username, String fullName, String practitionerId) {
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_PRACTITIONER_ID, practitionerId);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public void saveFullUserSession(String fullName, String email, String phone, String username,
            String practitionerId) {
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_PRACTITIONER_ID, practitionerId);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    // 🆕 ADD THIS METHOD - This is what's missing!
    /**
     * Simple method to save user ID after signup/login
     * 
     * @param userId The user's ID from database
     */
    public void saveUserId(int userId) {
        editor.putInt(KEY_USER_ID, userId);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getPhone() {
        return prefs.getString(KEY_PHONE, "");
    }

    public String getPractitionerId() {
        return prefs.getString(KEY_PRACTITIONER_ID, "");
    }

    public String getLocation() {
        return prefs.getString(KEY_LOCATION, "");
    }

    public void saveFullName(String name) {
        editor.putString(KEY_FULL_NAME, name).apply();
    }

    public void saveUsername(String username) {
        editor.putString(KEY_USERNAME, username).apply();
    }

    public void saveEmail(String email) {
        editor.putString(KEY_EMAIL, email).apply();
    }

    public void savePhone(String phone) {
        editor.putString(KEY_PHONE, phone).apply();
    }

    public void savePractitionerId(String practitionerId) {
        editor.putString(KEY_PRACTITIONER_ID, practitionerId).apply();
    }

    public void saveLocation(String location) {
        editor.putString(KEY_LOCATION, location).apply();
    }

    public void setFhirServerUrl(String url) {
        editor.putString(KEY_FHIR_SERVER_URL, url).apply();
    }

    public String getFhirServerUrl() {
        return prefs.getString(KEY_FHIR_SERVER_URL, "http://10.0.2.2:8080/fhir/");
    }

    public void setDarkMode(boolean isDarkMode) {
        editor.putBoolean(KEY_DARK_MODE, isDarkMode).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setFirstRunComplete() {
        editor.putBoolean(KEY_IS_FIRST_RUN, false).apply();
    }

    public boolean isFirstRun() {
        return prefs.getBoolean(KEY_IS_FIRST_RUN, true);
    }

    public void clearSession() {
        // Get current user ID before clearing
        int userId = prefs.getInt(KEY_USER_ID, -1);
        // Preserve profile picture path with user ID before clearing session
        String profilePicturePath = prefs.getString("profile_picture_path", null);
        
        // Clear all session data
        editor.clear().apply();
        
        // Restore profile picture path with user ID key if it exists
        if (profilePicturePath != null && userId > 0) {
            editor.putString("profile_picture_path_" + userId, profilePicturePath).apply();
        }
    }
    
    /**
     * Get profile picture path for current user
     */
    public String getProfilePicturePath() {
        int userId = prefs.getInt(KEY_USER_ID, -1);
        if (userId > 0) {
            // Try user-specific path first
            String userSpecificPath = prefs.getString("profile_picture_path_" + userId, null);
            if (userSpecificPath != null) {
                return userSpecificPath;
            }
        }
        // Fallback to generic path (for backward compatibility)
        return prefs.getString("profile_picture_path", null);
    }
    
    /**
     * Save profile picture path for current user
     */
    public void saveProfilePicturePath(String imagePath) {
        int userId = prefs.getInt(KEY_USER_ID, -1);
        if (userId > 0) {
            // Save with user-specific key
            editor.putString("profile_picture_path_" + userId, imagePath).apply();
        }
        // Also save generic path for backward compatibility
        editor.putString("profile_picture_path", imagePath).apply();
    }
    
    public SharedPreferences getSharedPreferences() {
        return prefs;
    }
}