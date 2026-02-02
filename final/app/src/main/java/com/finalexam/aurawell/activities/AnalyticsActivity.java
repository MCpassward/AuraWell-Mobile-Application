package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;
import com.finalexam.aurawell.database.DatabaseQueryHelper;
import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {
    
    // Risk category text views
    private TextView tvSevereCount, tvModerateCount, tvMildCount;
    private TextView tvTotalScreenings, tvThisWeek, tvThisMonth;
    private DatabaseQueryHelper queryHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_analytics);
            
            queryHelper = new DatabaseQueryHelper(this);
            
            // Setup header
            try {
                findViewById(R.id.btnBack).setOnClickListener(v -> finish());
                TextView headerTitle = findViewById(R.id.tvHeaderTitle);
                if (headerTitle != null) {
                    headerTitle.setText("Analytics");
                }
            } catch (Exception ignored) {}
            
            initViews();
            loadAnalytics();
            
            LogHelper.i("Analytics", "AnalyticsActivity initialized");
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "Analytics", "Error initializing analytics", e);
        }
    }
    
    private void initViews() {
        tvSevereCount = findViewById(R.id.tvSevereCount);
        tvModerateCount = findViewById(R.id.tvModerateCount);
        tvMildCount = findViewById(R.id.tvMildCount);

        tvTotalScreenings = findViewById(R.id.tvTotalScreenings);
        tvThisWeek = findViewById(R.id.tvThisWeek);
        tvThisMonth = findViewById(R.id.tvThisMonth);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this activity
        loadAnalytics();
    }
    
    private void loadAnalytics() {
        try {
            // Load total screenings
            int totalScreenings = queryHelper.getObservationsCount();
            if (tvTotalScreenings != null) {
                tvTotalScreenings.setText(String.valueOf(totalScreenings));
            }
            
            // Load this week's screenings
            int thisWeekCount = getThisWeekScreeningsCount();
            if (tvThisWeek != null) {
                tvThisWeek.setText(String.valueOf(thisWeekCount));
            }
            
            // Load this month's screenings
            int thisMonthCount = getThisMonthScreeningsCount();
            if (tvThisMonth != null) {
                tvThisMonth.setText(String.valueOf(thisMonthCount));
            }
            
            // Load risk-based counts (Severe, Moderate, Mild)
            int[] riskCounts = getRiskBasedCounts();
            if (tvSevereCount != null) {
                tvSevereCount.setText(String.valueOf(riskCounts[0])); // Severe (20+)
            }
            if (tvModerateCount != null) {
                tvModerateCount.setText(String.valueOf(riskCounts[1])); // Moderate (10-19)
            }
            if (tvMildCount != null) {
                tvMildCount.setText(String.valueOf(riskCounts[2])); // Mild (5-9)
            }
            
            // Load weekly trends
            setupWeeklyChart();
            
            LogHelper.i("Analytics", "Analytics loaded: " + totalScreenings + " total, " + 
                    thisWeekCount + " this week, " + thisMonthCount + " this month");
            
        } catch (Exception e) {
            LogHelper.e("Analytics", "Error loading analytics", e);
            // Set defaults on error
            if (tvTotalScreenings != null) tvTotalScreenings.setText("0");
            if (tvThisWeek != null) tvThisWeek.setText("0");
            if (tvThisMonth != null) tvThisMonth.setText("0");
            if (tvSevereCount != null) tvSevereCount.setText("0");
            if (tvModerateCount != null) tvModerateCount.setText("0");
            if (tvMildCount != null) tvMildCount.setText("0");
        }
    }
    
    private int getThisWeekScreeningsCount() {
        Cursor cursor = null;
        try {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long weekStart = cal.getTimeInMillis();
            
            cursor = queryHelper.getAllObservations();
            if (cursor != null && cursor.moveToFirst()) {
                int count = 0;
                do {
                    int colIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_CREATED_AT);
                    if (colIndex != -1) {
                        long createdAt = cursor.getLong(colIndex);
                        if (createdAt >= weekStart) {
                            count++;
                        }
                    }
                } while (cursor.moveToNext());
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Analytics", "Error getting this week's count", e);
            return 0;
        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }
    }
    
    private int getThisMonthScreeningsCount() {
        Cursor cursor = null;
        try {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long monthStart = cal.getTimeInMillis();
            
            cursor = queryHelper.getAllObservations();
            if (cursor != null && cursor.moveToFirst()) {
                int count = 0;
                do {
                    int colIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_CREATED_AT);
                    if (colIndex != -1) {
                        long createdAt = cursor.getLong(colIndex);
                        if (createdAt >= monthStart) {
                            count++;
                        }
                    }
                } while (cursor.moveToNext());
                cursor.close();
                return count;
            }
            return 0;
        } catch (Exception e) {
            LogHelper.e("Analytics", "Error getting this month's count", e);
            return 0;
        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }
    }
    
    private int[] getRiskBasedCounts() {
        // Returns [Severe (20+), Moderate (10-19), Mild (5-9)]
        int[] counts = new int[]{0, 0, 0};
        Cursor cursor = null;
        try {
            cursor = queryHelper.getAllObservations();
            if (cursor != null && cursor.moveToFirst()) {
                int scoreIdx = cursor.getColumnIndex(FhirDatabaseHelper.COL_SCREENING_SCORE);
                if (scoreIdx != -1) {
                    do {
                        int score = cursor.getInt(scoreIdx);
                        if (score >= 20) {
                            counts[0]++; // Severe
                        } else if (score >= 10) {
                            counts[1]++; // Moderate (10-19)
                        } else if (score >= 5) {
                            counts[2]++; // Mild (5-9)
                        }
                    } while (cursor.moveToNext());
                }
                cursor.close();
            }
        } catch (Exception e) {
            LogHelper.e("Analytics", "Error getting risk-based counts", e);
        } finally {
            if (cursor != null && !cursor.isClosed()) cursor.close();
        }
        return counts;
    }
    
    private void setupWeeklyChart() {
        try {
            com.finalexam.aurawell.view.SimpleBarChartView chart = findViewById(R.id.chartWeeklyTrends);
            if (chart == null) return;

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            
            // Go back 6 days to get a 7-day window ending today
            cal.add(Calendar.DAY_OF_YEAR, -6);
            long startOfPeriod = cal.getTimeInMillis();
            
            String[] labels = new String[7];
            float[] values = new float[7];
            int[] colors = new int[]{
                0xFF2196F3, // Blue
                0xFF4CAF50, // Green
                0xFFFFC107, // Amber
                0xFFFF5722, // Deep Orange
                0xFF9C27B0, // Purple
                0xFF00BCD4, // Cyan
                0xFFE91E63  // Pink
            };
            
            // Initialize labels and buckets
            Calendar dayCal = (Calendar) cal.clone();
            SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
            
            for (int i = 0; i < 7; i++) {
                labels[i] = dayFormat.format(dayCal.getTime());
                values[i] = 0;
                dayCal.add(Calendar.DAY_OF_YEAR, 1);
            }
            
            // Query data
            Cursor cursor = queryHelper.getAllObservations();
            if (cursor != null && cursor.moveToFirst()) {
                int creationIdx = cursor.getColumnIndex(FhirDatabaseHelper.COL_CREATED_AT);
                if (creationIdx != -1) {
                    do {
                        long createdAt = cursor.getLong(creationIdx);
                        if (createdAt >= startOfPeriod) {
                            // Find which bucket (0-6) this falls into
                            long diff = createdAt - startOfPeriod;
                            int dayIndex = (int) (diff / (24 * 60 * 60 * 1000L));
                            if (dayIndex >= 0 && dayIndex < 7) {
                                values[dayIndex]++;
                            }
                        }
                    } while (cursor.moveToNext());
                }
                cursor.close();
            }
            
            chart.setData(labels, values, colors);
            
        } catch (Exception e) {
            LogHelper.e("Analytics", "Error setting up chart", e);
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (queryHelper != null) {
            queryHelper.close();
        }
    }
}
