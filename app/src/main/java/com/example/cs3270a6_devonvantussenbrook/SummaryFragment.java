package com.example.cs3270a6_devonvantussenbrook;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SummaryFragment extends Fragment {

    private TextView tvSummary;

    // store latest values in case updateStats is called before view is ready fixed bug
    private String pendingName = "User";
    private int pendingGoal = 0;
    private int pendingActivityLevel = 3;
    private int pendingTotalCalories = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_summary, container, false);

        tvSummary = v.findViewById(R.id.tvSummary);

        // If we already received stats before the view existed, render them now
        render();

        return v;
    }

    public void updateStats(String name, int goal, int activityLevel, int totalCalories) {
        pendingName = (name == null || name.trim().isEmpty()) ? "User" : name.trim();
        pendingGoal = goal;
        pendingActivityLevel = activityLevel;
        pendingTotalCalories = totalCalories;

        render();
    }

    private void render() {
        if (tvSummary == null) return; // view not ready yet, will render in onCreateView

        int adjustedGoal = pendingGoal + (pendingActivityLevel - 3) * 150;
        int remaining = adjustedGoal - pendingTotalCalories;

        tvSummary.setText(
                pendingName + "\n" +
                        "Base Goal: " + pendingGoal + " kcal\n" +
                        "Adjusted Goal: " + adjustedGoal + " kcal\n" +
                        "Consumed: " + pendingTotalCalories + " kcal\n" +
                        "Remaining: " + remaining + " kcal"
        );
    }
}

