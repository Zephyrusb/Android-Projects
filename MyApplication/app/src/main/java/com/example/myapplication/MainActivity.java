package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.identity.BeginSignInRequest;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.auth.api.identity.SignInClient;
import com.google.android.gms.auth.api.identity.SignInCredential;
import com.google.android.gms.common.api.ApiException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "GoogleSignIn";
    private static final int REQ_ONE_TAP = 123;
    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String KEY_USERNAME = "USERNAME";
    private static final String KEY_USERTYPE = "USERTYPE";

    private SignInClient oneTapClient;
    private BeginSignInRequest signInRequest;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;

    private EditText emailEditText, passwordEditText;
    private Button continueButton;
    private ImageButton signInButton;
    private TextView tvForgotPassword;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // ✅ Auto-login if username AND userType exist
        if (sharedPreferences.contains(KEY_USERNAME) && sharedPreferences.contains(KEY_USERTYPE)) {
            String savedUsername = sharedPreferences.getString(KEY_USERNAME, "User");
            String userType = sharedPreferences.getString(KEY_USERTYPE, "");

            if ("driver".equalsIgnoreCase(userType)) {
                navigateTo(HomeActivity.class, savedUsername);
            } else if ("owner".equalsIgnoreCase(userType)) {
                navigateTo(HomeOwnerActivity.class, savedUsername);
            } else {
                navigateTo(UserCategoryActivity.class, savedUsername);
            }
            return;
        }

        oneTapClient = Identity.getSignInClient(this);
        signInRequest = BeginSignInRequest.builder()
                .setGoogleIdTokenRequestOptions(BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                        .setSupported(true)
                        .setServerClientId(getString(R.string.client_id))
                        .setFilterByAuthorizedAccounts(false)
                        .build())
                .build();

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        continueButton = findViewById(R.id.continueButton);
        signInButton = findViewById(R.id.myImageButton);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        Button btnCreateAccount = findViewById(R.id.btnCreateAccount);

        continueButton.setOnClickListener(v -> loginUser());
        signInButton.setOnClickListener(v -> signInWithGoogle());
        tvForgotPassword.setOnClickListener(v -> resetPassword());
        btnCreateAccount.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, RegisterActivity.class)));
    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email and Password required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null && user.isEmailVerified()) {
                            fetchFirstName(user.getUid());
                        } else {
                            Toast.makeText(this, "Email not verified! Check your inbox.", Toast.LENGTH_LONG).show();
                            if (user != null) {
                                user.sendEmailVerification();
                                mAuth.signOut();
                            }
                        }
                    } else {
                        handleAuthError(task.getException());
                    }
                });
    }

    private void fetchFirstName(String userId) {
        databaseReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String firstName = "User";
                if (snapshot.exists() && snapshot.child("firstName").getValue() != null) {
                    firstName = snapshot.child("firstName").getValue(String.class);
                }

                sharedPreferences.edit().putString(KEY_USERNAME, firstName).apply();
                Toast.makeText(MainActivity.this, "Welcome " + firstName, Toast.LENGTH_SHORT).show();
                checkUserTypeAndRedirect(userId, firstName);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("DatabaseError", "Failed to fetch user data: " + error.getMessage());
                checkUserTypeAndRedirect(userId, "User");
            }
        });
    }

    private void checkUserTypeAndRedirect(String userId, String firstName) {
        DatabaseReference ref = databaseReference.child(userId).child("userType");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Intent intent;
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString(KEY_USERNAME, firstName);

                if (snapshot.exists()) {
                    String userType = snapshot.getValue(String.class);
                    editor.putString(KEY_USERTYPE, userType);

                    if ("driver".equalsIgnoreCase(userType)) {
                        intent = new Intent(MainActivity.this, HomeActivity.class);
                    } else if ("owner".equalsIgnoreCase(userType)) {
                        intent = new Intent(MainActivity.this, HomeOwnerActivity.class);
                    } else {
                        intent = new Intent(MainActivity.this, UserCategoryActivity.class);
                    }
                } else {
                    intent = new Intent(MainActivity.this, UserCategoryActivity.class);
                }

                editor.apply();
                intent.putExtra("USERNAME", firstName);
                startActivity(intent);
                finish();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resetPassword() {
        String email = emailEditText.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "Enter your email to reset password", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Password reset link sent to your email", Toast.LENGTH_LONG).show();
                    } else {
                        handleAuthError(task.getException());
                    }
                });
    }

    private void signInWithGoogle() {
        oneTapClient.beginSignIn(signInRequest)
                .addOnSuccessListener(this, result -> {
                    try {
                        startIntentSenderForResult(result.getPendingIntent().getIntentSender(), REQ_ONE_TAP, null, 0, 0, 0);
                    } catch (Exception e) {
                        Log.e(TAG, "Couldn't start One Tap UI", e);
                    }
                })
                .addOnFailureListener(this, e -> Log.e(TAG, "Sign-in failed", e));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_ONE_TAP) {
            try {
                SignInCredential credential = oneTapClient.getSignInCredentialFromIntent(data);
                String idToken = credential.getGoogleIdToken();
                if (idToken != null) {
                    firebaseAuthWithGoogle(idToken);
                }
            } catch (ApiException e) {
                Log.e(TAG, "Sign-in failed", e);
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential firebaseCredential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(firebaseCredential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            String userId = user.getUid();
                            String firstName = user.getDisplayName();
                            String email = user.getEmail();

                            DatabaseReference userRef = databaseReference.child(userId);
                            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    if (!snapshot.exists()) {
                                        User newUser = new User(firstName, "", email, "");
                                        userRef.setValue(newUser);
                                    }

                                    sharedPreferences.edit().putString(KEY_USERNAME, firstName).apply();
                                    fetchFirstName(userId);
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    Log.e("DatabaseError", "Failed to store user data: " + error.getMessage());
                                }
                            });
                        }
                    } else {
                        handleAuthError(task.getException());
                    }
                });
    }

    private void handleAuthError(Exception exception) {
        String errorMessage = exception != null ? exception.getMessage() : "Unknown error";
        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
        Log.e("AuthError", errorMessage);
    }

    private void navigateTo(Class<?> targetActivity, String username) {
        Intent intent = new Intent(MainActivity.this, targetActivity);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        finish();
    }
}
