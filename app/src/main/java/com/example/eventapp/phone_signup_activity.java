package com.example.eventapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import com.example.eventapp.Utils.UserSessionManager;
import com.example.eventapp.databinding.ActivityPhoneSignupBinding;

public class phone_signup_activity extends AppCompatActivity {
    private ActivityPhoneSignupBinding binding;
    private UserSessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize view binding
        binding = ActivityPhoneSignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new UserSessionManager(this);

        // Automatically focus on the phone number input field
        binding.edtPhoneNo.requestFocus();

        // Handle continue button click
        binding.btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String phoneNum = binding.edtPhoneNo.getText().toString().trim();

                if (isValidPhoneNumber(phoneNum)) {
                    // Store phone number in session manager for later use
                    sessionManager.storePhoneNumber(phoneNum);

                    // Also store in shared preferences for easy access
                    getSharedPreferences("phone_prefs", MODE_PRIVATE)
                            .edit()
                            .putString("verified_phone", phoneNum)
                            .apply();

                    // Navigate to OTP verification activity
                    Intent signupToOtp = new Intent(phone_signup_activity.this, OtpVerificationActivity.class);
                    signupToOtp.putExtra("phone_num", phoneNum);
                    startActivity(signupToOtp);
                } else {
                    // Show an error for invalid phone number
                    binding.edtPhoneNo.setError("Enter a valid 10-digit phone number");
                }
            }
        });
    }

    private boolean isValidPhoneNumber(String phoneNum) {
        // Ensure the phone number is not empty and has exactly 10 digits
        return !TextUtils.isEmpty(phoneNum) && phoneNum.length() == 10 && phoneNum.matches("\\d+");
    }
}