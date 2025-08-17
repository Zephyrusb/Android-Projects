package com.example.exp2;

import androidx.appcompat.app.AppCompatActivity;

import android.app.WallpaperManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    Button btnStart, btnNext, btnSet;
    Handler handler = new Handler();
    WallpaperManager wm;
    int[] images = {R.drawable.wall1, R.drawable.wall2, R.drawable.wall3};
    int i = 0;
    boolean isRunning = false;

    Runnable changeWallpaper = new Runnable() {
        @Override
        public void run() {
            try {
                wm.setResource(images[i]);
                i = (i + 1) % images.length;
            } catch (Exception e) {
                e.printStackTrace();
            }
            handler.postDelayed(this, 5000); // auto change every 5 sec
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        wm = WallpaperManager.getInstance(this);

        btnStart = findViewById(R.id.btnStart);
        btnNext = findViewById(R.id.btnNext);
        btnSet = findViewById(R.id.btnSet);

        // Auto change toggle
        btnStart.setOnClickListener(v -> {
            if (!isRunning) {
                handler.post(changeWallpaper);
                isRunning = true;
                Toast.makeText(MainActivity.this, "Auto wallpaper change started", Toast.LENGTH_SHORT).show();
            } else {
                handler.removeCallbacks(changeWallpaper);
                isRunning = false;
                Toast.makeText(MainActivity.this, "Auto wallpaper change stopped", Toast.LENGTH_SHORT).show();
            }
        });

        // Manually preview next wallpaper
        btnNext.setOnClickListener(v -> {
            i = (i + 1) % images.length;
            Toast.makeText(MainActivity.this, "Selected wallpaper #" + (i + 1), Toast.LENGTH_SHORT).show();
        });

        // Apply selected wallpaper immediately
        btnSet.setOnClickListener(v -> {
            try {
                wm.setResource(images[i]);
                Toast.makeText(MainActivity.this, "Wallpaper applied", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(MainActivity.this, "Error setting wallpaper", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
