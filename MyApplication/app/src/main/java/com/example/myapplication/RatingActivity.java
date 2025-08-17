package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import android.widget.EditText;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;



public class RatingActivity extends BaseActivity {

    private ImageView[] stars = new ImageView[5];

    private EditText etFeedback;

    private TextView tvCharCount;

    private int selectedRating = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        etFeedback = findViewById(R.id.et_feedback);

        stars[0] = findViewById(R.id.star1);
        stars[1] = findViewById(R.id.star2);
        stars[2] = findViewById(R.id.star3);
        stars[3] = findViewById(R.id.star4);
        stars[4] = findViewById(R.id.star5);

        for (int i = 0; i < stars.length; i++) {
            final int index = i;
            stars[i].setOnClickListener(v -> updateRating(index + 1));
        }


        findViewById(R.id.btn_submit_rating).setOnClickListener(v -> submitRating());

        tvCharCount = findViewById(R.id.tv_char_count);
        etFeedback.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s.length();
                tvCharCount.setText(len + "/100");

                // Fade-in animation
                tvCharCount.animate()
                        .scaleX(1.2f).scaleY(1.2f)
                        .setDuration(150)
                        .withEndAction(() -> tvCharCount.animate().scaleX(1f).scaleY(1f).setDuration(150))
                        .start();

            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });


    }


    private void updateRating(int rating) {
        selectedRating = rating;
        for (int i = 0; i < 5; i++) {
            if (i < rating) {
                stars[i].setImageResource(R.drawable.ic_star_filled); // filled star
            } else {
                stars[i].setImageResource(R.drawable.ic_star_empty);  // empty star
            }
        }
    }

    private void submitRating() {
        if (selectedRating == 0) {
            Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String username = getIntent().getStringExtra("USERNAME");
        String feedback = etFeedback.getText().toString().trim();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        // Save rating and feedback
        ref.child("rating").setValue(selectedRating);
        ref.child("feedback").setValue(feedback)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Thanks for your feedback!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RatingActivity.this, HomeActivity.class);
                    intent.putExtra("USERNAME", username);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to submit feedback", Toast.LENGTH_SHORT).show();
                });
    }
}