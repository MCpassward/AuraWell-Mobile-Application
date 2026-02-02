package com.finalexam.aurawell.fragments;

import com.finalexam.aurawell.R;
import com.finalexam.aurawell.activities.*;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class PatientsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        TextView textView = new TextView(getContext());
        textView.setText("Patients Tab");
        textView.setTextSize(24);
        textView.setGravity(android.view.Gravity.CENTER);
        return textView;
    }
}


