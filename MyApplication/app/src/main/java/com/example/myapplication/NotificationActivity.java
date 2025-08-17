package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.ArrayList;

public class NotificationActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private ImageView emptyBellIcon;
    private TextView emptyLabel;

    private List<String> notifications = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        recyclerView = findViewById(R.id.notificationRecyclerView);
        emptyBellIcon = findViewById(R.id.bellIcon);
        emptyLabel = findViewById(R.id.noNotificationText);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 👉 Add dummy data for testing (you can later fetch from DB/API)
        // Uncomment this block to test
        /*
        notifications.add("Truck #112 has been assigned.");
        notifications.add("Route updated for delivery #202.");
        notifications.add("New delivery scheduled at 3 PM.");
        */

        updateUI();
    }


    private void updateUI() {
        if (notifications.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyBellIcon.setVisibility(View.VISIBLE);
            emptyLabel.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyBellIcon.setVisibility(View.GONE);
            emptyLabel.setVisibility(View.GONE);
            recyclerView.setAdapter(new NotificationAdapter(notifications));
        }
    }
}
