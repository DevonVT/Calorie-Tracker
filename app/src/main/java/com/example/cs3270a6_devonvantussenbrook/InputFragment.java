package com.example.cs3270a6_devonvantussenbrook;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;


public class InputFragment extends Fragment {

    public interface OnInputChangedListener {
        void onStatsChanged(String name, int goal, int activityLevel, int totalCalories);
    }

    private OnInputChangedListener listener;

    private EditText etName, etGoal, etMeal;
    private TextView tvActivityLabel, tvTimer;
    private SeekBar sbActivity;
    private Button btnAddMeal, btnStartTimer;

    private int activityLevel = 3;
    private int totalCalories = 0;

    private CountDownTimer countDownTimer;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (OnInputChangedListener) context;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_input, container, false);

        etName = v.findViewById(R.id.etName);
        etGoal = v.findViewById(R.id.etGoal);
        etMeal = v.findViewById(R.id.etMeal);

        tvActivityLabel = v.findViewById(R.id.tvActivityLabel);
        tvTimer = v.findViewById(R.id.tvTimer);

        sbActivity = v.findViewById(R.id.sbActivity);
        btnAddMeal = v.findViewById(R.id.btnAddMeal);
        btnStartTimer = v.findViewById(R.id.btnStartTimer);

        // (3) SeekBar
        sbActivity.setProgress(activityLevel - 1);
        updateActivityLabel(activityLevel);

        sbActivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                activityLevel = progress + 1;
                updateActivityLabel(activityLevel);
                notifyStats();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // (8) TextWatcher (live validation + live updates)
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnAddMeal.setEnabled(isValidInt(etGoal) && isValidInt(etMeal));
                notifyStats();
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        etGoal.addTextChangedListener(watcher);
        etMeal.addTextChangedListener(watcher);
        etName.addTextChangedListener(watcher);

        // (2) Button click: Add Meal
        btnAddMeal.setOnClickListener(view -> {
            if (!isValidInt(etMeal)) {
                Toast.makeText(getContext(), "Enter meal calories", Toast.LENGTH_SHORT).show(); // (5)
                return;
            }

            int meal = Integer.parseInt(etMeal.getText().toString().trim());
            totalCalories += meal;
            etMeal.setText("");

            Toast.makeText(getContext(), "Meal added!", Toast.LENGTH_SHORT).show(); // (5)
            notifyStats(); // (1)
        });

        // (7) Timer: CountDownTimer
        btnStartTimer.setOnClickListener(view -> startMealTimerMinutes(20));

        // initial push
        notifyStats();

        return v;
    }

    private void startMealTimerMinutes(int minutes) {
        if (countDownTimer != null) countDownTimer.cancel();

        long millis = minutes * 60L * 1000L;
        countDownTimer = new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long msLeft) {
                long sec = msLeft / 1000;
                long m = sec / 60;
                long s = sec % 60;
                tvTimer.setText(String.format(Locale.US, "Timer: %02d:%02d", m, s));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("Timer: DONE");
                Toast.makeText(getContext(), "Time to eat / stop eating!", Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    private void updateActivityLabel(int level) {
        tvActivityLabel.setText("Activity Level: " + level + "/5");
    }

    private void notifyStats() {
        String name = etName.getText().toString().trim();
        int goal = isValidInt(etGoal) ? Integer.parseInt(etGoal.getText().toString().trim()) : 0;
        if (listener != null) {
            listener.onStatsChanged(name, goal, activityLevel, totalCalories);
        }
    }

    private boolean isValidInt(EditText et) {
        String t = et.getText().toString().trim();
        if (t.isEmpty()) return false;
        try {
            int v = Integer.parseInt(t);
            return v >= 0;
        } catch (Exception e) {
            return false;
        }
    }

    // called from Options Menu
    public void resetDay() {
        totalCalories = 0;
        if (countDownTimer != null) countDownTimer.cancel();
        tvTimer.setText("Timer: --:--");
        notifyStats();
    }

    // (9) Intent with parameters
    public void openPlan() {
        String name = etName.getText().toString().trim();
        int goal = isValidInt(etGoal) ? Integer.parseInt(etGoal.getText().toString().trim()) : 0;

        Intent i = new Intent(getActivity(), PlanActivity.class);
        i.putExtra("name", name);
        i.putExtra("goal", goal);
        i.putExtra("activityLevel", activityLevel);
        i.putExtra("totalCalories", totalCalories);
        startActivity(i);
    }
}
