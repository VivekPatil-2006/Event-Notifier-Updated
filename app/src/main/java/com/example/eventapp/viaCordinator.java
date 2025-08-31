package com.example.eventapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.eventapp.Utils.UserSessionManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class viaCordinator extends AppCompatActivity {

    ImageView b1, b2;
    private UserSessionManager sessionManager;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_via_cordinator);

        sessionManager = new UserSessionManager(this);
        firestore = FirebaseFirestore.getInstance();

        b1 = findViewById(R.id.chatting);
        b1.setOnClickListener(view -> checkUserExistence());

        b2 = findViewById(R.id.Notice);
        b2.setOnClickListener(view -> {
            Intent intent = new Intent(viaCordinator.this, notice.class);
            startActivity(intent);
        });
    }

    private void checkUserExistence() {
        // First check if user already has an active session
        if (sessionManager.isUserLoggedIn()) {
            // ✅ Directly go to Users List for chatting
            Intent intent = new Intent(viaCordinator.this, UsersListActivity.class);
            startActivity(intent);
            return;
        }

        // Else, check if phone number is verified
        String phoneNumber = getVerifiedPhoneNumber();

        if (phoneNumber != null) {
            // Check if this phone number exists in Firestore
            checkUserInFirestore(phoneNumber);
        } else {
            // No phone number found → go to phone signup
            goToVerification();
        }
    }

    private String getVerifiedPhoneNumber() {
        // Try shared preferences first
        SharedPreferences prefs = getSharedPreferences("phone_prefs", MODE_PRIVATE);
        String phoneNumber = prefs.getString("verified_phone", null);

        // If not found, check session manager
        if (phoneNumber == null) {
            phoneNumber = sessionManager.getPhoneNumber();
        }

        return phoneNumber;
    }

    private void checkUserInFirestore(String phoneNumber) {
        firestore.collection("Users")
                .whereEqualTo("PHONENUMBER", phoneNumber)  // ✅ FIXED field name
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null
                            && !task.getResult().isEmpty()) {

                        // ✅ User exists in Firestore
                        for (DocumentSnapshot document : task.getResult().getDocuments()) {
                            String userId = document.getId();
                            String userName = document.getString("NAME");           // ✅
                            String profileImage = document.getString("PROFILEIMAGE"); // ✅

                            // Create user session
                            sessionManager.createUserSession(userId, phoneNumber, userName, profileImage);

                            // Go directly to Users List Activity
                            Intent intent = new Intent(viaCordinator.this, UsersListActivity.class);
                            startActivity(intent);
                            finish();
                            return;
                        }
                    } else {
                        // ❌ User not found → go to ProfileSetupActivity
                        goToNameActivity(phoneNumber);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error checking user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    goToVerification();
                });
    }

    private void goToNameActivity(String phoneNumber) {
        Intent intent = new Intent(viaCordinator.this, ProfileSetupActivity.class);
        intent.putExtra("phone_number", phoneNumber);
        startActivity(intent);
    }

    private void goToVerification() {
        Intent intent = new Intent(viaCordinator.this, phone_signup_activity.class);
        startActivity(intent);
    }
}
