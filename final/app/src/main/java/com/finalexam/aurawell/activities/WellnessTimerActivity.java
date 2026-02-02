package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;

public class WellnessTimerActivity extends AppCompatActivity {
    
    private static final String CHANNEL_ID = "wellness_timer_channel";
    private static final long WORK_TIME_MILLIS = 25 * 60 * 1000;
    private static final long BREAK_TIME_MILLIS = 5 * 60 * 1000;
    
    private TextView tvTimer, tvMode, tvWorkTime, tvBreakTime, tvSessionCount;
    private Button btnStart, btnPause, btnReset;
    
    private CountDownTimer timer;
    private long timeLeftMillis = WORK_TIME_MILLIS;
    private boolean timerRunning = false;
    private boolean isWorkMode = true;
    private long totalWorkTime = 0;
    private long totalBreakTime = 0;
    private int completedSessions = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_wellness_timer);
            
            createNotificationChannel();
            initViews();
            setupHeader();
            setupClickListeners();
            loadStats();
            
            // FEATURE 9: Restore timer state
            restoreTimerState();
            
            LogHelper.i("WellnessTimer", "WellnessTimerActivity initialized");
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "WellnessTimer", "Error initializing timer", e);
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        saveTimerState();
    }
    
    // FEATURE 9: Save timer state to SharedPreferences
    private void saveTimerState() {
        android.content.SharedPreferences sp = getSharedPreferences("timer_prefs", MODE_PRIVATE);
        sp.edit()
            .putLong("time_left", timeLeftMillis)
            .putBoolean("timer_running", timerRunning)
            .putBoolean("is_work_mode", isWorkMode)
            .putInt("completed_sessions", completedSessions)
            .putLong("pause_time", System.currentTimeMillis()) // Track when we left
            .apply();
    }
    
    // FEATURE 9: Restore timer state from SharedPreferences
    private void restoreTimerState() {
        android.content.SharedPreferences sp = getSharedPreferences("timer_prefs", MODE_PRIVATE);
        timeLeftMillis = sp.getLong("time_left", WORK_TIME_MILLIS);
        boolean wasRunning = sp.getBoolean("timer_running", false);
        isWorkMode = sp.getBoolean("is_work_mode", true);
        completedSessions = sp.getInt("completed_sessions", 0);
        long pauseTime = sp.getLong("pause_time", 0);
        
        // If timer was running, calculate time elapsed while away
        if (wasRunning && pauseTime > 0) {
            long elapsed = System.currentTimeMillis() - pauseTime;
            timeLeftMillis = Math.max(0, timeLeftMillis - elapsed);
            timerRunning = true;
        }
        
        updateTimerDisplay();
        if (timerRunning) {
            startTimer();
        }
    }
    
    private void setupHeader() {
        try {
            findViewById(R.id.btnBack).setOnClickListener(v -> finish());
            ((TextView)findViewById(R.id.tvHeaderTitle)).setText("Wellness Timer");
        } catch (Exception ignored) {}
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Wellness Timer", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Wellness break reminders");
            
            NotificationManager mgr = getSystemService(NotificationManager.class);
            mgr.createNotificationChannel(channel);
        }
    }
    
    private void initViews() {
        tvTimer = findViewById(R.id.tvTimer);
        tvMode = findViewById(R.id.tvMode);
        tvWorkTime = findViewById(R.id.tvWorkTime);
        tvBreakTime = findViewById(R.id.tvBreakTime);
        tvSessionCount = findViewById(R.id.tvSessionCount);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
    }
    
    private void setupClickListeners() {
        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnReset.setOnClickListener(v -> resetTimer());
    }
    
    private void loadStats() {
        updateTimerDisplay();
    }
    
    private void startTimer() {
        timer = new CountDownTimer(timeLeftMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                if (isWorkMode) totalWorkTime += 1000;
                else totalBreakTime += 1000;
                updateTimerDisplay();
            }
            
            @Override
            public void onFinish() {
                timerRunning = false;
                if (isWorkMode) {
                    // Work completed, prompt for break
                    showBreakPrompt();
                } else {
                    // Break completed = full cycle done, increment sessions
                    completedSessions++;
                    isWorkMode = true;
                    timeLeftMillis = WORK_TIME_MILLIS;
                    updateTimerDisplay();
                    ErrorHandler.showSuccess(WellnessTimerActivity.this, 
                        "Session " + completedSessions + " complete!");
                }
            }
        }.start();
        
        timerRunning = true;
        btnStart.setEnabled(false);
        btnPause.setEnabled(true);
    }
    
    private void showBreakPrompt() {
        new AlertDialog.Builder(this)
            .setTitle("Work Session Complete!")
            .setMessage("Take a 5-minute break?")
            .setPositiveButton("Yes", (d, w) -> {
                isWorkMode = false;
                timeLeftMillis = BREAK_TIME_MILLIS;
                updateTimerDisplay();
                startTimer();
            })
            .setNegativeButton("No", (d, w) -> {
                isWorkMode = true;
                timeLeftMillis = WORK_TIME_MILLIS;
                updateTimerDisplay();
            })
            .show();
    }
    
    private void pauseTimer() {
        if (timer != null) timer.cancel();
        timerRunning = false;
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
    }
    
    private void resetTimer() {
        if (timer != null) timer.cancel();
        isWorkMode = true;
        timeLeftMillis = WORK_TIME_MILLIS;
        timerRunning = false;
        updateTimerDisplay();
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
    }
    
    private void updateTimerDisplay() {
        int mins = (int) (timeLeftMillis / 1000) / 60;
        int secs = (int) (timeLeftMillis / 1000) % 60;
        tvTimer.setText(String.format("%02d:%02d", mins, secs));
        
        tvMode.setText(isWorkMode ? "Work Mode" : "Break Mode");
        tvWorkTime.setText(formatTime(totalWorkTime));
        tvBreakTime.setText(formatTime(totalBreakTime));
        tvSessionCount.setText(String.valueOf(completedSessions));
    }
    
    private String formatTime(long millis) {
        int mins = (int) (millis / 1000) / 60;
        int hrs = mins / 60;
        mins = mins % 60;
        return hrs > 0 ? hrs + "h " + mins + "m" : mins + "m";
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}

