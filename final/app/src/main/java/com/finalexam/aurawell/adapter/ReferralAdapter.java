package com.finalexam.aurawell.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.finalexam.aurawell.R;
import com.finalexam.aurawell.model.ReferralOption;

import java.util.List;

public class ReferralAdapter extends RecyclerView.Adapter<ReferralAdapter.ViewHolder> {
    
    private List<ReferralOption> referrals;
    private OnReferralClickListener listener;
    
    public interface OnReferralClickListener {
        void onReferralClick(ReferralOption referral);
    }
    
    public ReferralAdapter(List<ReferralOption> referrals, OnReferralClickListener listener) {
        this.referrals = referrals;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_referral, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReferralOption referral = referrals.get(position);
        
        holder.tvName.setText(referral.getName());
        holder.tvCategory.setText(referral.getCategory());
        holder.tvDescription.setText(referral.getDescription());
        holder.tvAddress.setText(referral.getAddress());
        holder.tvPhone.setText(referral.getPhone());
        
        // Style emergency cards differently
        if (referral.isEmergency()) {
            holder.tvBadge.setVisibility(View.VISIBLE);
            holder.tvBadge.setText("EMERGENCY");
        } else {
            holder.tvBadge.setVisibility(View.GONE);
        }
        
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReferralClick(referral);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return referrals.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName, tvCategory, tvDescription, tvAddress, tvPhone, tvBadge;
        
        ViewHolder(View view) {
            super(view);
            cardView = (CardView) view;
            tvName = view.findViewById(R.id.tvReferralName);
            tvCategory = view.findViewById(R.id.tvReferralCategory);
            tvDescription = view.findViewById(R.id.tvReferralDescription);
            tvAddress = view.findViewById(R.id.tvReferralAddress);
            tvPhone = view.findViewById(R.id.tvReferralPhone);
            tvBadge = view.findViewById(R.id.tvEmergencyBadge);
        }
    }
}
