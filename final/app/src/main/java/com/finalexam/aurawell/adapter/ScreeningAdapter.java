package com.finalexam.aurawell.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying screening items in RecyclerView
 */
public class ScreeningAdapter extends RecyclerView.Adapter<ScreeningAdapter.ScreeningViewHolder> {
    
    private List<ScreeningItem> screenings = new ArrayList<>();
    private OnScreeningClickListener listener;
    
    public interface OnScreeningClickListener {
        void onScreeningClick(ScreeningItem screening);
    }
    
    public void setScreenings(List<ScreeningItem> screenings) {
        this.screenings = screenings;
        notifyDataSetChanged();
    }
    
    public void setOnScreeningClickListener(OnScreeningClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ScreeningViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_screening, parent, false);
        return new ScreeningViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ScreeningViewHolder holder, int position) {
        ScreeningItem screening = screenings.get(position);
        holder.bind(screening, listener);
    }
    
    @Override
    public int getItemCount() {
        return screenings.size();
    }
    
    static class ScreeningViewHolder extends RecyclerView.ViewHolder {
        TextView tvPatient, tvDate, tvScore, tvSeverity;
        
        ScreeningViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPatient = itemView.findViewById(R.id.tvScreeningPatient);
            tvDate = itemView.findViewById(R.id.tvScreeningDate);
            tvScore = itemView.findViewById(R.id.tvScreeningScore);
            tvSeverity = itemView.findViewById(R.id.tvScreeningSeverity);
        }
        
        void bind(ScreeningItem screening, OnScreeningClickListener listener) {
            tvPatient.setText(screening.getPatientName());
            tvDate.setText(screening.getDate());
            tvScore.setText(String.valueOf(screening.getScore()));
            
            // Set severity and color
            String severity = getSeverity(screening.getScore());
            int color = getSeverityColor(screening.getScore());
            tvSeverity.setText(severity);
            tvSeverity.setTextColor(color);
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onScreeningClick(screening);
                }
            });
        }
        
        private String getSeverity(int score) {
            if (score <= 4) return "Minimal";
            if (score <= 9) return "Mild";
            if (score <= 14) return "Moderate";
            if (score <= 19) return "Mod. Severe";
            return "Severe";
        }
        
        private int getSeverityColor(int score) {
            if (score <= 4) return 0xFF00A651; // Green
            if (score <= 9) return 0xFFFFEB3B; // Yellow
            if (score <= 14) return 0xFFFF9800; // Orange
            if (score <= 19) return 0xFFFF5722; // Deep Orange
            return 0xFFD32F2F; // Red
        }
    }
    
    // Simple data class
    public static class ScreeningItem {
        private String patientId;
        private String patientName;
        private String date;
        private int score;
        
        public ScreeningItem(String patientId, String patientName, String date, int score) {
            this.patientId = patientId;
            this.patientName = patientName;
            this.date = date;
            this.score = score;
        }
        
        public String getPatientId() { return patientId; }
        public String getPatientName() { return patientName; }
        public String getDate() { return date; }
        public int getScore() { return score; }
    }
}
