package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class UserCategoryActivity extends AppCompatActivity {

    private CardView cardDriver, cardOwner;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;
    private String firstName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_category); // Make sure this layout has card_driver and card_owner

        cardDriver = findViewById(R.id.card_driver);
        cardOwner = findViewById(R.id.card_owner);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Not logged in. Please login first.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(UserCategoryActivity.this, MainActivity.class));
            finish();
            return;
        }

        // Get UID and Database reference
        String userId = currentUser.getUid();
        usersRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);

        // ✅ Get firstName passed from MainActivity
        Intent intent = getIntent();
        firstName = intent.getStringExtra("USERNAME");

        // When user selects DRIVER
        cardDriver.setOnClickListener(v -> {
            usersRef.child("userType").setValue("driver")
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "You selected Driver", Toast.LENGTH_SHORT).show();
                        Intent driverIntent = new Intent(UserCategoryActivity.this, HomeActivity.class);
                        driverIntent.putExtra("USERNAME", firstName);
                        startActivity(driverIntent);
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to set userType: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        // When user selects OWNER
        cardOwner.setOnClickListener(v -> {
            usersRef.child("userType").setValue("owner")
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "You selected Owner", Toast.LENGTH_SHORT).show();
                        Intent ownerIntent = new Intent(UserCategoryActivity.this, HomeOwnerActivity.class);
                        ownerIntent.putExtra("USERNAME", firstName);
                        startActivity(ownerIntent);
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to set userType: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });
    }
}
