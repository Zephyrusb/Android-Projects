package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;

public class SettingsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setTitle("Settings"); // Optional: set title
        ImageButton settingsButton = findViewById(R.id.settingsButton);

        // Hide or disable the settings button on settings page
        if (settingsButton != null) {
            settingsButton.setVisibility(View.GONE); // Optionally: settingsButton.setEnabled(false);


    }
}

}
