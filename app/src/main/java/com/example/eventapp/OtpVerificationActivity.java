package com.example.eventapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import com.example.eventapp.Utils.UserSessionManager;
import com.example.eventapp.databinding.ActivityOtpVerificationBinding;
import java.util.Random;

public class OtpVerificationActivity extends AppCompatActivity {
    private ActivityOtpVerificationBinding binding;
    private String phoneNum, generatedOtp;
    private long timeout = 60;
    private Handler handler;
    private Runnable runnable;
    private UserSessionManager sessionManager;

    private static final boolean DEBUG_MODE = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new UserSessionManager(this);

        // Get phone number and set screen
        getPhoneNumberAndSetScreen();

        // Generate and display OTP
        generateAndDisplayOtp();

        // Verify button click listener
        binding.btnVerify.setOnClickListener(view -> {
            String enteredOtp = binding.edtOtp.getText().toString().trim();
            verifyOtp(enteredOtp);
        });

        // Resend OTP button click listener
        binding.btnSendAgainOtp.setOnClickListener(view -> {
            generateAndDisplayOtp();
        });

        // Show debug OTP if in debug mode
        if (DEBUG_MODE) {
            binding.debugOtpContainer.setVisibility(View.VISIBLE);
            binding.txtDebugOtp.setText(generatedOtp);
        }
    }

    private void generateAndDisplayOtp() {
        Random random = new Random();
        int otpValue = 100000 + random.nextInt(900000);
        generatedOtp = String.valueOf(otpValue);

        String message = "Your OTP is: " + generatedOtp;
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        if (DEBUG_MODE) {
            binding.txtDebugOtp.setText(generatedOtp);
        }

        startResendTimer();
        Log.d("OTP_DEBUG", "Generated OTP: " + generatedOtp);
    }

    private void verifyOtp(String enteredOtp) {
        if (enteredOtp.isEmpty() || enteredOtp.length() < 6) {
            binding.edtOtp.setError("Enter a valid OTP");
            return;
        }

        if (enteredOtp.equals(generatedOtp)) {
            Toast.makeText(this, "OTP verified successfully!", Toast.LENGTH_SHORT).show();

            // Store the verified phone number permanently
            storeVerifiedPhoneNumber(phoneNum);

            // Navigate to NameActivity with phone number
            Intent intent = new Intent(OtpVerificationActivity.this, ProfileSetupActivity.class);
            intent.putExtra("phone_number", phoneNum);
            startActivity(intent);
            finish();
        } else {
            binding.edtOtp.setError("Incorrect OTP. Please try again.");
            Toast.makeText(this, "Incorrect OTP. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void storeVerifiedPhoneNumber(String phoneNumber) {
        // Store in shared preferences for permanent access
        SharedPreferences prefs = getSharedPreferences("phone_prefs", MODE_PRIVATE);
        prefs.edit()
                .putString("verified_phone", phoneNumber)
                .putBoolean("is_verified", true)
                .apply();

        // Also store in session manager
        sessionManager.storePhoneNumber(phoneNumber);
    }

    private void startResendTimer() {
        binding.btnSendAgainOtp.setEnabled(false);
        timeout = 60;

        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                if (timeout > 0) {
                    binding.btnSendAgainOtp.setText(String.format("Resend OTP in %d seconds", timeout));
                    timeout--;
                    handler.postDelayed(this, 1000);
                } else {
                    binding.btnSendAgainOtp.setEnabled(true);
                    binding.btnSendAgainOtp.setText("Generate New OTP");
                }
            }
        };
        handler.post(runnable);
    }

    private void getPhoneNumberAndSetScreen() {
        Intent intent = getIntent();
        phoneNum = intent.getStringExtra("phone_num");
        if (phoneNum != null) {
            binding.txtPhoneNum.setText(String.format("+91 %s", phoneNum));
        } else {
            // Fallback: try to get from shared preferences
            phoneNum = getSharedPreferences("phone_prefs", MODE_PRIVATE)
                    .getString("verified_phone", null);
            if (phoneNum != null) {
                binding.txtPhoneNum.setText(String.format("+91 %s", phoneNum));
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}