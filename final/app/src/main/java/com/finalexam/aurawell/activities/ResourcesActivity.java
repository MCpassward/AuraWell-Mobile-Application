package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;

public class ResourcesActivity extends AppCompatActivity {
    
    private CardView cardCopingStrategies, cardWarningSign, cardCrisisHotlines, cardSelfCare;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_resources);
            
            // Set page title and back button
            try {
                findViewById(R.id.btnBack).setOnClickListener(v -> finish());
                ((android.widget.TextView)findViewById(R.id.tvHeaderTitle)).setText("Learn");
            } catch (Exception ignored) {}
            
            initViews();
            setupClickListeners();
            
            // Setup bottom navigation
            com.finalexam.aurawell.utils.BottomNavigationHelper.setupBottomNavigation(this);
            
            LogHelper.i("Resources", "ResourcesActivity initialized");
            
        } catch (Exception e) {
            ErrorHandler.handleError(this, "Resources", "Error initializing resources", e);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh profile picture in bottom navigation
        com.finalexam.aurawell.utils.BottomNavigationHelper.refreshProfilePicture(this);
    }
    
    private void initViews() {
        cardCopingStrategies = findViewById(R.id.cardCopingStrategies);
        cardWarningSign = findViewById(R.id.cardWarningSign);
        cardCrisisHotlines = findViewById(R.id.cardCrisisHotlines);
        cardSelfCare = findViewById(R.id.cardSelfCare);
    }
    
    private void setupClickListeners() {
        cardCopingStrategies.setOnClickListener(v -> showCopingStrategies());
        cardWarningSign.setOnClickListener(v -> showWarningSigns());
        cardCrisisHotlines.setOnClickListener(v -> showCrisisHotlines());
        cardSelfCare.setOnClickListener(v -> showSelfCare());
    }
    
    private void showCopingStrategies() {
        // Create dialog with text AND clickable references
        String message = "Coping Strategies for Depression\n\n" +
            "• Deep breathing exercises\n" +
            "• Regular physical activity\n" +
            "• Maintain sleep schedule\n" +
            "• Connect with supportive people\n" +
            "• Practice mindfulness\n" +
            "• Engage in enjoyable activities\n\n" +
            "Tap below to learn more:";
            
        new android.app.AlertDialog.Builder(this)
            .setTitle("💡 Coping Strategies")
            .setMessage(message)
            .setPositiveButton("YouTube: Coping Skills", (d, w) -> {
                openUrl("https://www.youtube.com/results?search_query=depression+coping+strategies");
            })
            .setNegativeButton("Article: WHO Mental Health", (d, w) -> {
                openUrl("https://www.who.int/news-room/fact-sheets/detail/mental-health-strengthening-our-response");
            })
            .setNeutralButton("Close", null)
            .show();
    }
    
    private void showWarningSigns() {
        String message = "Warning Signs of Depression\n\n" +
            "• Persistent sad or empty mood\n" +
            "• Loss of interest in activities\n" +
            "• Significant weight changes\n" +
            "• Sleep disturbances\n" +
            "• Fatigue or low energy\n" +
            "• Feelings of worthlessness\n" +
            "• Difficulty concentrating\n" +
            "• Thoughts of self-harm\n\n" +
            "If you notice these signs, seek help!";
            
        new android.app.AlertDialog.Builder(this)
            .setTitle("⚠️ Warning Signs")
            .setMessage(message)
            .setPositiveButton("Learn More (YouTube)", (d, w) -> {
                openUrl("https://www.youtube.com/results?search_query=depression+warning+signs");
            })
            .setNegativeButton("Close", null)
            .show();
    }
    
    private void showCrisisHotlines() {
        String message = "Rwanda Crisis Hotlines & Support\n\n" +
            "Ndera Neuropsychiatric Hospital\n" +
            "📞 +250 252 501 649\n\n" +
            "Rwanda Biomedical Center (RBC)\n" +
            "📞 114 (Toll-free)\n\n" +
            "WHO Mental Health Support\n" +
            "📞 +250 788 304 900\n\n" +
            "Police Emergency: 112\n" +
            "Ambulance:  912\n\n" +
            "If crisis, reach out immediately!";
            
        new android.app.AlertDialog.Builder(this)
            .setTitle("📞 Crisis Hotlines")
            .setMessage(message)
            .setPositiveButton("WHO Mental Health Guide", (d, w) -> {
                openUrl("https://www.who.int/teams/mental-health-and-substance-use");
            })
            .setNegativeButton("Close", null)
            .show();
    }
    
    private void showSelfCare() {
        String message = "Self-Care Tips for CHWs\n\n" +
            "• Set boundaries with work hours\n" +
            "• Take regular breaks\n" +
            "• Practice self-compassion\n" +
            "• Seek supervision/support\n" +
            "• Maintain your own health\n" +
            "• Connect with peers\n" +
            "• Recognize signs of burnout\n\n" +
            "Remember: You can't pour from an empty cup!";
            
        new android.app.AlertDialog.Builder(this)
            .setTitle("🌟 Self-Care")
            .setMessage(message)
            .setPositiveButton("Burnout Prevention (Article)", (d, w) -> {
                openUrl("https://www.who.int/mental_health/evidence/burn-out/en/");
            })
            .setNegativeButton("Meditation (YouTube)", (d, w) -> {
                openUrl("https://www.youtube.com/results?search_query=meditation+for+healthcare+workers");
            })
            .setNeutralButton("Close", null)
            .show();
    }
    
    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            ErrorHandler.showInfo(this, "Please install a web browser to view this link");
        }
    }
}

