package com.finalexam.aurawell.fragments;

import com.finalexam.aurawell.R;
import com.finalexam.aurawell.activities.*;
import com.finalexam.aurawell.database.DatabaseQueryHelper;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        // Setup click listeners for wellness cards
        setupWellnessCardListeners(view);
        
        // Setup view all button
        view.findViewById(R.id.btn_view_all).setOnClickListener(v -> 
            Toast.makeText(getContext(), "View All Screenings", Toast.LENGTH_SHORT).show()
        );
        
        // Setup stat values
        setupStats(view);
        
        // Setup activity values
        setupActivityValues(view);
        
        return view;
    }

    private void setupWellnessCardListeners(View view) {
        // Setup New Screening Card
        View cardNewScreening = view.findViewById(R.id.card_new_screening);
        setupWellnessCard(cardNewScreening, R.drawable.ic_file_text, "New Screening", R.color.primary_green);
        cardNewScreening.setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), NewScreeningActivity.class))
        );
        
        // Setup Wellness Timer Card
        View cardWellnessTimer = view.findViewById(R.id.card_wellness_timer);
        setupWellnessCard(cardWellnessTimer, R.drawable.ic_clock, "Wellness Timer", R.color.primary_blue);
        cardWellnessTimer.setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), WellnessTimerActivity.class))
        );
        
        // Setup My Patients Card
        View cardMyPatients = view.findViewById(R.id.card_my_patients);
        setupWellnessCard(cardMyPatients, R.drawable.ic_users, "My Patients", R.color.primary_green);
        cardMyPatients.setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), PatientListActivity.class))
        );
        
        // Setup Resources Card
        View cardResources = view.findViewById(R.id.card_resources);
        setupWellnessCard(cardResources, R.drawable.ic_book, "Resources", R.color.primary_blue);
        cardResources.setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), ResourcesActivity.class))
        );
        
        // Setup Analytics Card
        View cardAnalytics = view.findViewById(R.id.card_analytics);
        setupWellnessCard(cardAnalytics, R.drawable.ic_bar_chart, "Analytics", R.color.primary_green);
        cardAnalytics.setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), AnalyticsActivity.class))
        );
        
        // Setup Referrals Card
        View cardReferrals = view.findViewById(R.id.card_referrals);
        setupWellnessCard(cardReferrals, R.drawable.ic_building, "Referrals", R.color.primary_blue);
        cardReferrals.setOnClickListener(v -> 
            startActivity(new Intent(getActivity(), ReferralActivity.class))
        );
    }
    
    private void setupWellnessCard(View cardView, int iconRes, String label, int colorRes) {
        if (cardView != null) {
            android.widget.ImageView iconView = cardView.findViewById(R.id.iv_card_icon);
            android.widget.TextView labelView = cardView.findViewById(R.id.tv_card_label);
            
            if (iconView != null) {
                iconView.setImageResource(iconRes);
                iconView.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));
            }
            
            if (labelView != null) {
                labelView.setText(label);
                labelView.setTextColor(ContextCompat.getColor(requireContext(), colorRes));
            }
        }
    }
    
    private void setupStats(View view) {
        // Get real counts from database
        DatabaseQueryHelper queryHelper = new DatabaseQueryHelper(requireContext());
        int screeningsCount = queryHelper.getObservationsCount();
        int patientsCount = queryHelper.getPatientsCount();
        
        // Get referrals count directly from DB helper
        com.finalexam.aurawell.database.FhirDatabaseHelper dbHelper = new com.finalexam.aurawell.database.FhirDatabaseHelper(requireContext());
        int referralsCount = 0;
        android.database.sqlite.SQLiteDatabase db = null;
        android.database.Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + com.finalexam.aurawell.database.FhirDatabaseHelper.TABLE_REFERRALS, null);
            if (cursor != null && cursor.moveToFirst()) {
                referralsCount = cursor.getInt(0);
                cursor.close();
            }
        } catch (Exception e) {
            com.finalexam.aurawell.utils.LogHelper.e("HomeFragment", "Error getting referrals count", e);
        } finally {
            if (dbHelper != null) dbHelper.close();
        }

        // Set stat values
        View statScreenings = view.findViewById(R.id.stat_screenings);
        if (statScreenings != null) {
            TextView tvNumber = statScreenings.findViewById(R.id.tv_stat_number);
            TextView tvLabel = statScreenings.findViewById(R.id.tv_stat_label);
            if (tvNumber != null) tvNumber.setText(String.valueOf(screeningsCount));
            if (tvLabel != null) tvLabel.setText("Screenings");
        }
        
        View statPatients = view.findViewById(R.id.stat_patients);
        if (statPatients != null) {
            TextView tvNumber = statPatients.findViewById(R.id.tv_stat_number);
            TextView tvLabel = statPatients.findViewById(R.id.tv_stat_label);
            if (tvNumber != null) tvNumber.setText(String.valueOf(patientsCount));
            if (tvLabel != null) tvLabel.setText("Patients");
        }
        
        View statReferrals = view.findViewById(R.id.stat_referrals);
        if (statReferrals != null) {
            TextView tvNumber = statReferrals.findViewById(R.id.tv_stat_number);
            TextView tvLabel = statReferrals.findViewById(R.id.tv_stat_label);
            if (tvNumber != null) tvNumber.setText(String.valueOf(referralsCount));
            if (tvLabel != null) tvLabel.setText("Referrals");
        }
        
        queryHelper.close();
    }
    
    private void setupActivityValues(View view) {
        // Set activity values - focusing on today's activity
        DatabaseQueryHelper queryHelper = new DatabaseQueryHelper(requireContext());
        com.finalexam.aurawell.database.FhirDatabaseHelper dbHelper = new com.finalexam.aurawell.database.FhirDatabaseHelper(requireContext());
        
        // Get today's counts similar to DashboardActivity logic
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        String today = sdf.format(new java.util.Date());
        
        int todayScreenings = 0;
        int todayPatients = 0;
        int todayReferrals = 0;
        
        android.database.sqlite.SQLiteDatabase db = null;
        android.database.Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            
            // Screenings
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + com.finalexam.aurawell.database.FhirDatabaseHelper.TABLE_OBSERVATIONS + 
                " WHERE date(" + com.finalexam.aurawell.database.FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?", new String[]{today});
            if (cursor != null && cursor.moveToFirst()) { todayScreenings = cursor.getInt(0); cursor.close(); }
            
            // Patients
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + com.finalexam.aurawell.database.FhirDatabaseHelper.TABLE_PATIENTS + 
                " WHERE date(" + com.finalexam.aurawell.database.FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?", new String[]{today});
            if (cursor != null && cursor.moveToFirst()) { todayPatients = cursor.getInt(0); cursor.close(); }
            
            // Referrals
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + com.finalexam.aurawell.database.FhirDatabaseHelper.TABLE_REFERRALS + 
                " WHERE date(" + com.finalexam.aurawell.database.FhirDatabaseHelper.COL_CREATED_AT + "/1000, 'unixepoch') = ?", new String[]{today});
            if (cursor != null && cursor.moveToFirst()) { todayReferrals = cursor.getInt(0); cursor.close(); }
            
        } catch (Exception e) {
            com.finalexam.aurawell.utils.LogHelper.e("HomeFragment", "Error getting today's stats", e);
        } finally {
            if (dbHelper != null) dbHelper.close();
        }

        View activityScreenings = view.findViewById(R.id.activity_screenings);
        if (activityScreenings != null) {
            TextView tvLabel = activityScreenings.findViewById(R.id.tv_activity_label);
            TextView tvValue = activityScreenings.findViewById(R.id.tv_activity_value);
            if (tvLabel != null) tvLabel.setText("Completed Screenings");
            if (tvValue != null) tvValue.setText(String.valueOf(todayScreenings));
        }
        
        View activityPatients = view.findViewById(R.id.activity_patients);
        if (activityPatients != null) {
            TextView tvLabel = activityPatients.findViewById(R.id.tv_activity_label);
            TextView tvValue = activityPatients.findViewById(R.id.tv_activity_value);
            if (tvLabel != null) tvLabel.setText("New Patients Registered");
            if (tvValue != null) tvValue.setText(String.valueOf(todayPatients));
        }
        
        View activityReferrals = view.findViewById(R.id.activity_referrals);
        if (activityReferrals != null) {
            TextView tvLabel = activityReferrals.findViewById(R.id.tv_activity_label);
            TextView tvValue = activityReferrals.findViewById(R.id.tv_activity_value);
            if (tvLabel != null) tvLabel.setText("Pending Referrals");
            if (tvValue != null) tvValue.setText(String.valueOf(todayReferrals));
        }
        
        queryHelper.close();
    }
}


