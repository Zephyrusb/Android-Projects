package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import android.app.AlertDialog;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends BaseActivity {

    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String KEY_USERNAME = "USERNAME";

    private MaterialCardView cardJobs, navigationCard;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home); // Injected inside base_drawer.xml

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitConfirmationDialog();
            }
        });
        // Initialize UI Elements
        cardJobs = findViewById(R.id.card_jobs);
        navigationCard = findViewById(R.id.card_navigation);
        tvWelcome = findViewById(R.id.tvWelcome);

        // Get username from Intent or SharedPreferences
        String username = getIntent().getStringExtra("USERNAME");

        if (username == null || username.trim().isEmpty()) {
            SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            username = sharedPreferences.getString(KEY_USERNAME, "Guest");
        }

        tvWelcome.setText("Welcome, " + username + "!");

        // Set click listeners
        cardJobs.setOnClickListener(v -> openActivity(JobsActivity.class));

        navigationCard.setOnClickListener(v -> openActivity(NavigationActivity.class));
    }

    private void showExitConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Exit App")
                .setMessage("Are you sure you want to exit the app?")
                .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                .setNegativeButton("No", null)
                .show();
    }

}
