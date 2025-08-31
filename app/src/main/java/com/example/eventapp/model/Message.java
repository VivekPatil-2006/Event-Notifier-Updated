package com.example.eventapp.model;

import com.google.firebase.Timestamp;

public class Message {
    private String senderId;
    private String receiverId;
    private String text;
    private String imageUrl;   // ✅ new field for images
    private Timestamp timestamp;

    // Empty constructor required for Firestore
    public Message() {}

    public Message(String senderId, String receiverId, String text, String imageUrl, Timestamp timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.text = text;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
    }

    // --- Setters ---
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    public void setText(String text) { this.text = text; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    // --- Getters ---
    public String getSenderId() { return senderId; }
    public String getReceiverId() { return receiverId; }
    public String getText() { return text; }
    public String getImageUrl() { return imageUrl; }
    public Timestamp getTimestamp() { return timestamp; }
}
