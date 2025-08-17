package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class HomeOwnerActivity extends BaseActivity {

    MaterialCardView cardPostJob, cardPostedJobs, cardAvailableDrivers, cardApplications, cardMyDrivers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_owner);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitConfirmationDialog();
            }
        });

        // Bind views
        cardPostJob = findViewById(R.id.cardPostJob);
        cardPostedJobs = findViewById(R.id.cardPostedJobs);
        cardAvailableDrivers = findViewById(R.id.cardAvailableDrivers);
        cardApplications = findViewById(R.id.cardApplications);
        cardMyDrivers = findViewById(R.id.cardMyDrivers);

        // Set click listeners
        cardPostJob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeOwnerActivity.this, PostJobActivity.class);
                startActivity(intent);
            }
        });

        cardPostedJobs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeOwnerActivity.this, PostedJobsActivity.class);
                startActivity(intent);
            }
        });

        cardAvailableDrivers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeOwnerActivity.this, AvailableDriversActivity.class);
                startActivity(intent);
            }
        });

        cardApplications.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeOwnerActivity.this, ApplicationsActivity.class);
                startActivity(intent);
            }
        });

        cardMyDrivers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeOwnerActivity.this, MyDriversActivity.class);
                startActivity(intent);
            }
        });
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

