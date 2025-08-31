package com.example.eventapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import com.example.eventapp.databinding.ActivityProfileSetupBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.UUID;

public class ProfileSetupActivity extends AppCompatActivity {

    private ActivityProfileSetupBinding binding;
    private String phoneNumber;
    private Uri selectedImageUri;
    private FirebaseFirestore db;
    private StorageReference storageRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileSetupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference("profile_images");
        progressDialog = new ProgressDialog(this);

        // Get phone number from intent
        phoneNumber = getIntent().getStringExtra("phone_number");

        // Image picker
        binding.imgProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, 101);
        });

        // Save button
        binding.btnSave.setOnClickListener(v -> {
            String name = binding.edtName.getText().toString().trim();
            if (name.isEmpty()) {
                binding.edtName.setError("Enter your name");
                return;
            }
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please select a profile image", Toast.LENGTH_SHORT).show();
                return;
            }

            uploadImageAndSaveData(name);
        });
    }

    private void uploadImageAndSaveData(String name) {
        progressDialog.setMessage("Saving profile...");
        progressDialog.show();

        String imageId = UUID.randomUUID().toString();
        StorageReference imgRef = storageRef.child(imageId + ".jpg");

        imgRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot ->
                        imgRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            saveUserToFirestore(name, uri.toString());
                        })
                )
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveUserToFirestore(String name, String imageUrl) {
        HashMap<String, Object> user = new HashMap<>();
        user.put("NAME", name);
        user.put("PHONENUMBER", phoneNumber);
        user.put("PROFILEIMAGE", imageUrl);
        user.put("CREATEDAT", Timestamp.now());


        // Save under Users collection, doc ID = phone number
        DocumentReference userDoc = db.collection("Users").document(phoneNumber);
        userDoc.set(user).addOnCompleteListener(task -> {
            progressDialog.dismiss();
            if (task.isSuccessful()) {
                Toast.makeText(ProfileSetupActivity.this, "Profile saved!", Toast.LENGTH_SHORT).show();

                // Go to Users List Activity
                Intent intent = new Intent(ProfileSetupActivity.this, UsersListActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(ProfileSetupActivity.this, "Error: " + task.getException(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK) {
            selectedImageUri = data.getData();
            binding.imgProfile.setImageURI(selectedImageUri);
        }
    }
}
