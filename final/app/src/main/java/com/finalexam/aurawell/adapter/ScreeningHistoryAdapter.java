package com.finalexam.aurawell.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.R;
import com.finalexam.aurawell.model.ScreeningHistory;

import java.util.List;

public class ScreeningHistoryAdapter extends RecyclerView.Adapter<ScreeningHistoryAdapter.ViewHolder> {
    
    private List<ScreeningHistory> screenings;
    private OnScreeningClickListener listener;
    
    public interface OnScreeningClickListener {
        void onScreeningClick(ScreeningHistory screening);
    }
    
    public ScreeningHistoryAdapter(List<ScreeningHistory> screenings, OnScreeningClickListener listener) {
        this.screenings = screenings;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_screening_history, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScreeningHistory screening = screenings.get(position);
        
        holder.tvPatientName.setText(screening.getPatientName());
        holder.tvDate.setText(screening.getDate());
        holder.tvScore.setText("Score: " + screening.getTotalScore());
        holder.tvSeverity.setText(screening.getSeverity());
        
        // Set severity badge color
        int color = ScreeningHistory.getSeverityColor(screening.getSeverity());
        holder.tvSeverity.setBackgroundColor(color);
        
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onScreeningClick(screening);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return screenings.size();
    }
    
    public void updateList(List<ScreeningHistory> newScreenings) {
        this.screenings = newScreenings;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvPatientName, tvDate, tvScore, tvSeverity;
        
        ViewHolder(View view) {
            super(view);
            cardView = (CardView) view;
            tvPatientName = view.findViewById(R.id.tvHistoryPatientName);
            tvDate = view.findViewById(R.id.tvHistoryDate);
            tvScore = view.findViewById(R.id.tvHistoryScore);
            tvSeverity = view.findViewById(R.id.tvHistorySeverity);
        }
    }
}
