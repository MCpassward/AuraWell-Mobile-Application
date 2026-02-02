package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.adapter.ReferralAdapter;
import com.finalexam.aurawell.model.ReferralOption;
import com.finalexam.aurawell.utils.ErrorHandler;
import com.finalexam.aurawell.utils.LogHelper;

import com.finalexam.aurawell.utils.DashboardDataHelper;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;

public class ReferralActivity extends AppCompatActivity {

    private RecyclerView rvReferrals;
    private ReferralAdapter adapter;
    private List<ReferralOption> referrals = new ArrayList<>();
    private String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_referral);

            // Setup header
            try {
                findViewById(R.id.btnBack).setOnClickListener(v -> finish());
                ((TextView)findViewById(R.id.tvHeaderTitle)).setText("Mental Health Referrals");
            } catch (Exception ignored) {}

            initViews();

            patientId = getIntent().getStringExtra("patientId");

            loadReferrals();

            LogHelper.i("Referral", "ReferralActivity initialized");

        } catch (Exception e) {
            ErrorHandler.handleError(this, "Referral", "Error initializing referrals", e);
        }
    }

    private void initViews() {
        rvReferrals = findViewById(R.id.rvReferrals);
        rvReferrals.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadReferrals() {
        // Real Rwandan mental health referral data
        referrals.clear();

        // Emergency/Crisis Services (top priority)
        referrals.add(new ReferralOption(
                "Rwanda Crisis Helpline",
                "Emergency Hotline",
                "24/7 Mental Health Crisis Support",
                "Ministry of Health Rwanda",
                "114",
                true
        ));

        referrals.add(new ReferralOption(
                "Befrienders Rwanda",
                "Emergency Hotline",
                "Suicide Prevention & Emotional Support",
                "24/7 Confidential Listening Service",
                "+250 788 203 331",
                true
        ));

        referrals.add(new ReferralOption(
                "Gender-Based Violence Hotline",
                "Emergency Hotline",
                "Crisis Support for GBV Survivors",
                "ISANGE One Stop Center",
                "3677",
                true
        ));

        // Psychiatric Centers & Hospitals
        referrals.add(new ReferralOption(
                "Ndera Neuropsychiatric Hospital",
                "Psychiatric Hospital",
                "Inpatient & Outpatient Mental Health Services",
                "Gasabo District, Kigali",
                "+250 252 585 329",
                false
        ));

        referrals.add(new ReferralOption(
                "Rwanda Military Hospital (RMH)",
                "Psychiatric Services",
                "Mental Health Department",
                "Kanombe, Kigali",
                "+250 252 583 803",
                false
        ));

        // Counselling Services
        referrals.add(new ReferralOption(
                "Health Development Initiative (HDI)",
                "Counselling Center",
                "Mental Health & Psychosocial Support",
                "Nyarugenge District, Kigali",
                "+250 788 305 803",
                false
        ));

        referrals.add(new ReferralOption(
                "WE-ACTx for Hope",
                "Mental Health Services",
                "Community-Based Psychosocial Support",
                "Kigali & Rural Areas",
                "+250 788 303 030",
                false
        ));

        // Setup adapter with click listeners
        adapter = new ReferralAdapter(referrals, referral -> {
            // Show options dialog
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(referral.getName())
                    .setMessage("What would you like to do?")
                    .setPositiveButton("Call", (d, w) -> {
                        makeCall(referral.getPhone());
                        saveReferral(referral, "called");
                    })
                    .setNegativeButton("SMS", (d, w) -> {
                        sendSMS(referral.getPhone());
                        saveReferral(referral, "sms_sent");
                    })
                    .setNeutralButton("Cancel", null)
                    .show();
        });

        rvReferrals.setAdapter(adapter);
    }

    private void makeCall(String phone) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phone));
            startActivity(intent);
        } catch (Exception e) {
            ErrorHandler.showInfo(this, "Unable to make call");
        }
    }

    private void sendSMS(String phone) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("sms:" + phone));
            startActivity(intent);
        } catch (Exception e) {
            ErrorHandler.showInfo(this, "Unable to send SMS");
        }
    }
    private void saveReferral(ReferralOption referral, String action) {
        try {
            DashboardDataHelper dataHelper = new DashboardDataHelper(this);
            Gson gson = new Gson();

            // Create JSON data
            String referralJson = gson.toJson(referral);

            // Save referral
            dataHelper.saveReferral(
                    patientId != null ? patientId : "Unknown",
                    "active", // status
                    referral.isEmergency() ? "critical" : "routine", // priority
                    referral.getName() + " (" + action + ")", // code/description
                    referralJson
            );

            dataHelper.close();
            LogHelper.i("Referral", "Referral saved: " + referral.getName());

        } catch (Exception e) {
            LogHelper.e("Referral", "Error saving referral", e);
        }
    }
}

