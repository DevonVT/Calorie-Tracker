package com.example.cs3270a6_devonvantussenbrook;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity implements InputFragment.OnInputChangedListener {

    private SummaryFragment summaryFragment;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Add fragments
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.inputContainer, new InputFragment())
                    .replace(R.id.summaryContainer, new SummaryFragment(), "SUMMARY")
                    .commit();
        }

        summaryFragment = (SummaryFragment) getSupportFragmentManager().findFragmentByTag("SUMMARY");
    }

    // (1) Fragment communication: InputFragment -> Activity -> SummaryFragment
    @Override
    public void onStatsChanged(String name, int goal, int activityLevel, int totalCalories) {
        SummaryFragment frag = (SummaryFragment) getSupportFragmentManager().findFragmentByTag("SUMMARY");
        if (frag != null) {
            frag.updateStats(name, goal, activityLevel, totalCalories);
        }
    }

    // (4) Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        InputFragment inputFrag = (InputFragment) getSupportFragmentManager().findFragmentById(R.id.inputContainer);

        if (item.getItemId() == R.id.menu_reset) {
            if (inputFrag != null) inputFrag.resetDay();
            Toast.makeText(this, "Day reset", Toast.LENGTH_SHORT).show(); // (5) Toast
            return true;
        } else if (item.getItemId() == R.id.menu_open_plan) {
            if (inputFrag != null) inputFrag.openPlan();
            return true;
        } else if (item.getItemId() == R.id.menu_about) {
            Toast.makeText(this, "Calorie Coach v1", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
