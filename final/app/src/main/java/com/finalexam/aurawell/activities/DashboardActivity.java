package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.adapter.ScreeningHistoryAdapter;
import com.finalexam.aurawell.database.DatabaseQueryHelper;
import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.model.ScreeningHistory;
import com.finalexam.aurawell.utils.DashboardDataHelper;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvGreeting, tvOnlineStatus, tvScreeningsCount, tvPatientsCount, tvReferralsCount;
    private CardView cardScreening, cardTimer, cardPatients, cardResources, cardAnalytics, cardReferrals;
    private RecyclerView rvRecentScreenings;
    private TextView btnViewAllScreenings;

    private SharedPreferencesHelper prefsHelper;
    private FhirDatabaseHelper dbHelper;
    private DatabaseQueryHelper queryHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply dark mode before setting content view
        prefsHelper = new SharedPreferencesHelper(this);
        applyDarkMode();

        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_dashboard);

            dbHelper = new FhirDatabaseHelper(this);
            queryHelper = new DatabaseQueryHelper(this);

            initViews();
            setupClickListeners();
            loadDashboardData();
            loadRecentScreenings();

            com.finalexam.aurawell.utils.BottomNavigationHelper.setupBottomNavigation(this);

        } catch (Exception e) {
            ErrorHandler.handleError(this, "Dashboard", "Error initializing dashboard", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
        loadRecentScreenings();
        // Refresh profile picture in bottom navigation
        com.finalexam.aurawell.utils.BottomNavigationHelper.refreshProfilePicture(this);
    }



    private void initViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        tvOnlineStatus = findViewById(R.id.tvOnlineStatus);
        tvScreeningsCount = findViewById(R.id.tvScreeningsCount);
        tvPatientsCount = findViewById(R.id.tvPatientsCount);
        tvReferralsCount = findViewById(R.id.tvReferralsCount);

        cardScreening = findViewById(R.id.cardScreening);
        cardTimer = findViewById(R.id.cardTimer);
        cardPatients = findViewById(R.id.cardPatients);
        cardResources = findViewById(R.id.cardResources);
        cardAnalytics = findViewById(R.id.cardAnalytics);
        cardReferrals = findViewById(R.id.cardReferrals);

        rvRecentScreenings = findViewById(R.id.rvRecentScreenings);
        btnViewAllScreenings = findViewById(R.id.btnViewAllScreenings);

        // Test if dark mode button exists
        View btnDarkModeTest = findViewById(R.id.btnDarkMode);
        if (btnDarkModeTest != null) {
            LogHelper.i("Dashboard", "Dark mode button found in initViews");
        } else {
            LogHelper.w("Dashboard", "Dark mode button NOT found in initViews!");
        }
    }

    private void setupClickListeners() {
        cardScreening.setOnClickListener(v -> {
            startActivity(new Intent(this, ScreeningQuestionnaireActivity.class));
        });

        cardTimer.setOnClickListener(v -> {
            startActivity(new Intent(this, WellnessTimerActivity.class));
        });

        cardPatients.setOnClickListener(v -> {
            startActivity(new Intent(this, PatientListActivity.class));
        });

        cardResources.setOnClickListener(v -> {
            startActivity(new Intent(this, ResourcesActivity.class));
        });

        cardAnalytics.setOnClickListener(v -> {
            startActivity(new Intent(this, AnalyticsActivity.class));
        });

        cardReferrals.setOnClickListener(v -> {
            startActivity(new Intent(this, ReferralActivity.class));
        });

        if (btnViewAllScreenings != null) {
            btnViewAllScreenings.setOnClickListener(v -> {
                startActivity(new Intent(this, ScreeningHistoryActivity.class));
            });
        }

        // Dark mode toggle - check both FrameLayout and ImageView
        View btnDarkMode = findViewById(R.id.btnDarkMode);
        ImageView ivDarkMode = findViewById(R.id.ivDarkMode);

        if (btnDarkMode != null) {
            btnDarkMode.setOnClickListener(v -> {
                LogHelper.i("Dashboard", "Dark mode button clicked (FrameLayout)");
                toggleDarkMode();
            });
        } else {
            LogHelper.w("Dashboard", "Dark mode button (FrameLayout) not found!");
        }

        // Also set click listener on ImageView as backup
        if (ivDarkMode != null) {
            ivDarkMode.setOnClickListener(v -> {
                LogHelper.i("Dashboard", "Dark mode button clicked (ImageView)");
                toggleDarkMode();
            });
        }
    }

    private void toggleDarkMode() {
        try {
            boolean currentMode = prefsHelper.isDarkMode();
            boolean newMode = !currentMode;

            LogHelper.i("Dashboard", "Toggling dark mode from " + currentMode + " to " + newMode);

            // Save new mode
            prefsHelper.setDarkMode(newMode);

            // Apply dark mode immediately
            AppCompatDelegate.setDefaultNightMode(
                    newMode
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO);

            // Show toast feedback
            Toast.makeText(this,
                    newMode ? "Dark mode enabled" : "Light mode enabled",
                    Toast.LENGTH_SHORT).show();

            // Restart activity to apply theme changes
            recreate();

            LogHelper.i("Dashboard", "Dark mode toggled to: " + newMode);
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error toggling dark mode", e);
            Toast.makeText(this, "Error toggling dark mode", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyDarkMode() {
        try {
            boolean isDarkMode = prefsHelper.isDarkMode();
            AppCompatDelegate.setDefaultNightMode(
                    isDarkMode
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO);
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error applying dark mode", e);
        }
    }

    private void loadDashboardData() {
        try {
            // Get greeting based on time
            int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            String greeting;
            if (hour < 12) {
                greeting = "Good Morning";
            } else if (hour < 18) {
                greeting = "Good Afternoon";
            } else {
                greeting = "Good Evening";
            }

            // Get user name
            String userName = prefsHelper.getFullName();
            if (userName == null || userName.isEmpty()) {
                userName = "Lorraine";
            }

            if (tvGreeting != null) {
                tvGreeting.setText(greeting + ", " + userName + "!");
            } else {
                LogHelper.e("Dashboard", "tvGreeting is null!");
            }

            // Get REAL counts from database - NOT hardcoded
            int screeningsCount = getRealScreeningsCount();
            int patientsCount = getRealPatientsCount();
            int referralsCount = getRealReferralsCount();

            // Get today's activity counts
            int todayScreenings = getTodayScreeningsCount();
            int todayPatients = getTodayPatientsCount();
            int todayReferrals = getTodayReferralsCount();

            // Update main stats - ALWAYS show real counts, never hardcoded
            if (tvScreeningsCount != null) tvScreeningsCount.setText(String.valueOf(screeningsCount));
            if (tvPatientsCount != null) tvPatientsCount.setText(String.valueOf(patientsCount));
            if (tvReferralsCount != null) tvReferralsCount.setText(String.valueOf(referralsCount));

            // Update today's activity section
            TextView tvTodayScreeningsCount = findViewById(R.id.tvTodayScreeningsCount);
            TextView tvTodayPatientsCount = findViewById(R.id.tvTodayPatientsCount);
            TextView tvTodayReferralsCount = findViewById(R.id.tvTodayReferralsCount);

            if (tvTodayScreeningsCount != null) {
                tvTodayScreeningsCount.setText(String.valueOf(todayScreenings));
            }
            if (tvTodayPatientsCount != null) {
                tvTodayPatientsCount.setText(String.valueOf(todayPatients));
            }
            if (tvTodayReferralsCount != null) {
                tvTodayReferralsCount.setText(String.valueOf(todayReferrals));
            }

            updateOnlineStatus();

            LogHelper.i("Dashboard", "Dashboard loaded: " + screeningsCount + " screenings, " +
                    patientsCount + " patients, " + referralsCount + " referrals");

        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error loading dashboard data", e);
            tvGreeting.setText("Welcome!");
            tvScreeningsCount.setText("0");
            tvPatientsCount.setText("0");
            tvReferralsCount.setText("0");
        }
    }

    // REAL database query methods - no hardcoding
    private int getRealScreeningsCount() {
        android.database.Cursor cursor = null;
        try {
            cursor = queryHelper.getAllObservations();
            if (cursor != null) {
                int count = cursor.getCount();
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error getting screenings count", e);
            return 0;
        }
    }

    private int getRealPatientsCount() {
        android.database.Cursor cursor = null;
        try {
            cursor = queryHelper.getAllPatients();
            if (cursor != null) {
                int count = cursor.getCount();
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error getting patients count", e);
            return 0;
        }
    }

    private int getRealReferralsCount() {
        android.database.sqlite.SQLiteDatabase db = null;
        android.database.Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_REFERRALS,
                    null);
            if (cursor != null && cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error getting referrals count", e);
            return 0;
        }
    }

    private int getTodayScreeningsCount() {
        android.database.sqlite.SQLiteDatabase db = null;
        android.database.Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();

            // Get today's date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());

            // Check observations table
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_OBSERVATIONS +
                            " WHERE date(" + FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?",
                    new String[] { today });

            if (cursor != null && cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error getting today's screenings count", e);
            return 0;
        }
    }

    private int getTodayPatientsCount() {
        android.database.sqlite.SQLiteDatabase db = null;
        android.database.Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();

            // Get today's date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());

            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_PATIENTS +
                            " WHERE date(" + FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?",
                    new String[] { today });

            if (cursor != null && cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error getting today's patients count", e);
            return 0;
        }
    }

    private int getTodayReferralsCount() {
        android.database.sqlite.SQLiteDatabase db = null;
        android.database.Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();

            // Get today's date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());

            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + FhirDatabaseHelper.TABLE_REFERRALS +
                            " WHERE date(" + FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?",
                    new String[] { today });

            if (cursor != null && cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error getting today's referrals count", e);
            return 0;
        }
    }

    private void loadRecentScreenings() {
        if (rvRecentScreenings == null) {
            LogHelper.w("Dashboard", "rvRecentScreenings not found");
            return;
        }

        List<ScreeningHistory> screenings = new ArrayList<>();

        try {
            // Get real screenings from database
            android.database.Cursor cursor = queryHelper.getRecentObservations(5);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    try {
                        // Get screening data
                        String screeningId = cursor.getString(cursor.getColumnIndex(FhirDatabaseHelper.COL_FHIR_ID));
                        String patientId = cursor
                                .getString(cursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_PATIENT_ID));
                        int score = cursor.getInt(cursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_SCORE));
                        long createdAt = cursor.getLong(cursor.getColumnIndex(FhirDatabaseHelper.COL_CREATED_AT));

                        // Get patient name from patients table (handles self-screenings automatically)
                        String patientName = getPatientName(patientId);

                        // Ensure patientId is set to "self" for self-screenings if name indicates it
                        if (patientName != null && (patientName.startsWith("Myself") || patientName.equals("Myself"))) {
                            patientId = "self";
                        }

                        // Determine risk level based on score
                        String riskLevel = determineRiskLevel(score);

                        // Format date
                        String formattedDate = formatScreeningDate(createdAt);

                        // Create ScreeningHistory object
                        ScreeningHistory history = new ScreeningHistory(
                                screeningId != null ? screeningId : "SCR-" + System.currentTimeMillis(),
                                patientId != null ? patientId : "PAT-000",
                                patientName,
                                score,
                                riskLevel,
                                formattedDate,
                                "",
                                createdAt);

                        screenings.add(history);

                    } catch (Exception e) {
                        LogHelper.e("Dashboard", "Error processing screening record", e);
                    }
                } while (cursor.moveToNext());
                cursor.close();
            }

            // If no real screenings, show message instead of dummy data
            if (screenings.isEmpty()) {
                // Show empty state message
                screenings.clear();
                ScreeningHistory emptyHistory = new ScreeningHistory(
                        "NO-SCR-001",
                        "none",
                        "No screenings yet",
                        0,
                        "None",
                        "Complete your first screening",
                        "",
                        System.currentTimeMillis());
                screenings.add(emptyHistory);
            }

            // Setup RecyclerView
            ScreeningHistoryAdapter adapter = new ScreeningHistoryAdapter(screenings, null);
            rvRecentScreenings.setLayoutManager(new LinearLayoutManager(this));
            rvRecentScreenings.setAdapter(adapter);

            LogHelper.i("Dashboard", "Loaded " + screenings.size() + " recent screenings");

        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error loading recent screenings", e);

            // Show error state
            List<ScreeningHistory> errorScreenings = new ArrayList<>();
            ScreeningHistory errorHistory = new ScreeningHistory(
                    "ERR-001",
                    "none",
                    "Error loading screenings",
                    0,
                    "Error",
                    "Try again later",
                    "",
                    System.currentTimeMillis());
            errorScreenings.add(errorHistory);

            ScreeningHistoryAdapter adapter = new ScreeningHistoryAdapter(errorScreenings, null);
            rvRecentScreenings.setLayoutManager(new LinearLayoutManager(this));
            rvRecentScreenings.setAdapter(adapter);
        }
    }

    private String getPatientName(String patientId) {
        // Check if it's a self-screening (case-insensitive)
        if (patientId == null || patientId.equalsIgnoreCase("self") || patientId.equalsIgnoreCase("SELF")) {
            // Get CHW's name from SharedPreferences
            String chwName = prefsHelper.getFullName();
            if (chwName != null && !chwName.isEmpty()) {
                return "Myself (" + chwName + ")";
            }
            return "Myself";
        }

        try {
            android.database.Cursor cursor = queryHelper.getPatientById(patientId);
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndex(FhirDatabaseHelper.COL_PATIENT_NAME));
                cursor.close();
                if (name != null && !name.isEmpty()) {
                    return name;
                }
            }
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error getting patient name for ID: " + patientId, e);
        }
        return "Unknown Patient";
    }

    private String determineRiskLevel(int score) {
        return ScreeningHistory.getSeverityFromScore(score);
    }

    private String formatScreeningDate(long timestamp) {
        try {
            Date date = new Date(timestamp);
            Date now = new Date();

            SimpleDateFormat todayFormat = new SimpleDateFormat("'Today', h:mm a", Locale.getDefault());
            SimpleDateFormat yesterdayFormat = new SimpleDateFormat("'Yesterday', h:mm a", Locale.getDefault());
            SimpleDateFormat regularFormat = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());

            // Check if it's today
            SimpleDateFormat dayFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            if (dayFormat.format(date).equals(dayFormat.format(now))) {
                return todayFormat.format(date);
            }

            // Check if it's yesterday
            Date yesterday = new Date(now.getTime() - 24 * 60 * 60 * 1000);
            if (dayFormat.format(date).equals(dayFormat.format(yesterday))) {
                return yesterdayFormat.format(date);
            }

            return regularFormat.format(date);

        } catch (Exception e) {
            return "Recent";
        }
    }

    private void updateOnlineStatus() {
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager) getSystemService(
                    android.content.Context.CONNECTIVITY_SERVICE);
            android.net.NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

            if (tvOnlineStatus != null) {
                if (isConnected) {
                    tvOnlineStatus.setText("Online");
                    tvOnlineStatus
                            .setTextColor(androidx.core.content.ContextCompat.getColor(this, android.R.color.white));
                } else {
                    tvOnlineStatus.setText("Offline");
                    tvOnlineStatus.setTextColor(
                            androidx.core.content.ContextCompat.getColor(this, R.color.status_offline_red));
                }
            }
        } catch (Exception e) {
            LogHelper.e("Dashboard", "Error checking online status", e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (queryHelper != null) {
            queryHelper.close();
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
