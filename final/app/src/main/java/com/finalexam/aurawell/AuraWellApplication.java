package com.finalexam.aurawell;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.finalexam.aurawell.utils.SharedPreferencesHelper;

/**
 * Application class to initialize dark mode globally
 */
public class AuraWellApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Apply dark mode preference on app startup
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        boolean isDarkMode = prefsHelper.isDarkMode();
        
        AppCompatDelegate.setDefaultNightMode(
            isDarkMode 
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}

