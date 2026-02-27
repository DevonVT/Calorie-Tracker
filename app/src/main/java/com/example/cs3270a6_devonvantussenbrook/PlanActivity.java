package com.example.cs3270a6_devonvantussenbrook;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;


public class PlanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan);

        TextView tvPlan = findViewById(R.id.tvPlan);

        Intent i = getIntent();
        String name = i.getStringExtra("name");
        int goal = i.getIntExtra("goal", 0);
        int activityLevel = i.getIntExtra("activityLevel", 3);
        int total = i.getIntExtra("totalCalories", 0);

        if (name == null || name.trim().isEmpty()) name = "User";

        tvPlan.setText(
                "Daily Plan for " + name + "\n\n" +
                        "Goal: " + goal + " kcal\n" +
                        "Activity: " + activityLevel + "/5\n" +
                        "Already consumed: " + total + " kcal\n\n" +
                        "Tip: Aim for protein + fiber at each meal."
        );
    }
}
