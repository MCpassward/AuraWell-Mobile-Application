package com.finalexam.aurawell.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.R;
import com.finalexam.aurawell.model.PatientItem;

import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {
    
    private final List<PatientItem> patients;
    private final OnPatientClickListener listener;
    
    private final int[] AVATAR_COLORS = {
        Color.parseColor("#48A999"),
        Color.parseColor("#4CAF50"),
        Color.parseColor("#2196F3"),
        Color.parseColor("#9C27B0"),
        Color.parseColor("#FF5722")
    };
    
    public interface OnPatientClickListener {
        void onPatientClick(PatientItem patient);
    }
    
    public PatientAdapter(List<PatientItem> patients, OnPatientClickListener listener) {
        this.patients = patients;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        PatientItem patient = patients.get(position);
        
        holder.tvName.setText(patient.getName());
        
        holder.tvInfo.setText(patient.getDisplayInfo());
        
        String initial = patient.getName() != null && !patient.getName().isEmpty()
                ? String.valueOf(patient.getName().charAt(0)).toUpperCase()
                : "P";
        holder.tvInitial.setText(initial);
        
        int colorIndex = position % AVATAR_COLORS.length;
        GradientDrawable drawable = (GradientDrawable) holder.avatarCircle.getBackground();
        drawable.setColor(AVATAR_COLORS[colorIndex]);
        
        // Click listener
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPatientClick(patient);
            }
        });
        
        // FEATURE 7: Long-press to delete
        holder.cardView.setOnLongClickListener(v -> {
            new android.app.AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Delete Patient")
                .setMessage("Delete " + patient.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int pos = holder.getAdapterPosition();
                    if (pos != -1) {
                        patients.remove(pos);
                        notifyItemRemoved(pos);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
            return true;
        });
    }
    
    @Override
    public int getItemCount() {
        return patients.size();
    }
    
    static class PatientViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName, tvInfo, tvInitial;
        View avatarCircle;
        
        PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvName = itemView.findViewById(R.id.tvPatientName);
            tvInfo = itemView.findViewById(R.id.tvPatientInfo);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            avatarCircle = itemView.findViewById(R.id.avatarCircle);
        }
    }
}
