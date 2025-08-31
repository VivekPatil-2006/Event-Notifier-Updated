package com.example.eventapp;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.adapter.ChatAdapter;
import com.example.eventapp.model.Message;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ChatAdapter chatAdapter;
    private ArrayList<Message> messages = new ArrayList<>();
    private EditText edtMessage;
    private ImageButton btnSend, btnAttach;

    private String myPhone, receiverPhone, receiverName, receiverImage;
    private String chatId;
    private FirebaseFirestore db;
    private CollectionReference messagesRef;
    private StorageReference storageRef;

    private static final int PICK_IMAGE_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        recyclerView = findViewById(R.id.recyclerChat);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);
        btnAttach = findViewById(R.id.btnAttach);

        myPhone = getSharedPreferences("phone_prefs", MODE_PRIVATE).getString("verified_phone", null);

        receiverPhone = getIntent().getStringExtra("receiverPhone");
        receiverName = getIntent().getStringExtra("receiverName");
        receiverImage = getIntent().getStringExtra("receiverImage");

        chatId = myPhone.compareTo(receiverPhone) < 0
                ? myPhone + "_" + receiverPhone
                : receiverPhone + "_" + myPhone;

        db = FirebaseFirestore.getInstance();
        messagesRef = db.collection("chats").document(chatId).collection("messages");
        storageRef = FirebaseStorage.getInstance().getReference("chat_images");

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatAdapter = new ChatAdapter(messages, myPhone);
        recyclerView.setAdapter(chatAdapter);

        loadMessages();

        btnSend.setOnClickListener(v -> sendMessage());

        btnAttach.setOnClickListener(v -> openImagePicker());
    }

    private void loadMessages() {
        messagesRef.orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (querySnapshot != null) {
                        messages.clear();
                        for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot) {
                            Message msg = doc.toObject(Message.class);
                            if (msg != null) {
                                messages.add(msg);
                            }
                        }
                        chatAdapter.notifyDataSetChanged();
                        recyclerView.scrollToPosition(messages.size() - 1);
                    }
                });
    }

    private void sendMessage() {
        String text = edtMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        Message message = new Message(myPhone, receiverPhone, text, null, Timestamp.now());
        messagesRef.add(message).addOnSuccessListener(docRef -> edtMessage.setText(""));
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                uploadImage(imageUri);
            }
        }
    }

    private void uploadImage(Uri imageUri) {
        StorageReference fileRef = storageRef.child(System.currentTimeMillis() + ".jpg");
        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    Message message = new Message(myPhone, receiverPhone, null, uri.toString(), Timestamp.now());
                    messagesRef.add(message);
                }))
                .addOnFailureListener(e -> Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
