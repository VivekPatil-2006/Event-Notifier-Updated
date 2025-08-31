package com.example.eventapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.adapter.UsersAdapter;
import com.example.eventapp.model.UserProfile;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class UsersListActivity extends AppCompatActivity implements UsersAdapter.OnUserClickListener {

    private RecyclerView recyclerView;
    private UsersAdapter usersAdapter;
    private ArrayList<UserProfile> usersList = new ArrayList<>();
    private FirebaseFirestore db;
    private String myPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users_list);

        recyclerView = findViewById(R.id.recyclerUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        usersAdapter = new UsersAdapter(usersList, this);
        recyclerView.setAdapter(usersAdapter);

        db = FirebaseFirestore.getInstance();

        // Get my phone number from shared prefs
        myPhone = getSharedPreferences("phone_prefs", MODE_PRIVATE).getString("verified_phone", null);

        fetchUsers();
    }

    private void fetchUsers() {
        db.collection("Users")
                .whereNotEqualTo("PHONENUMBER", myPhone)  // ✅ optimized query
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    usersList.clear();
                    for (DocumentSnapshot doc : querySnapshot) {
                        UserProfile user = doc.toObject(UserProfile.class);
                        if (user != null) {
                            usersList.add(user);
                        }
                    }
                    usersAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    @Override
    public void onUserClick(UserProfile user) {
        Intent intent = new Intent(UsersListActivity.this, ChatActivity.class);
        intent.putExtra("receiverPhone", user.getPHONENUMBER());
        intent.putExtra("receiverName", user.getNAME());
        intent.putExtra("receiverImage", user.getPROFILEIMAGE());
        startActivity(intent);
    }
}
