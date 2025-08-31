package com.example.eventapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.example.eventapp.R;
import com.example.eventapp.model.UserProfile;

import java.util.ArrayList;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {

    private final ArrayList<UserProfile> users;
    private final OnUserClickListener listener;

    // Listener interface for click handling
    public interface OnUserClickListener {
        void onUserClick(UserProfile user);
    }

    public UsersAdapter(ArrayList<UserProfile> users, OnUserClickListener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserProfile user = users.get(position);

        // ✅ Set Name & Phone
        holder.name.setText(user.getNAME());
        holder.phone.setText(user.getPHONENUMBER());

        // ✅ Load Profile Image with Glide
        Glide.with(holder.itemView.getContext())
                .load(user.getPROFILEIMAGE())
                .placeholder(R.drawable.ic_user) // default user icon
                .transform(new CircleCrop())     // rounded circle profile
                .into(holder.profile);

        // ✅ Handle click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView name, phone;
        ImageView profile;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtName);
            phone = itemView.findViewById(R.id.txtPhone);
            profile = itemView.findViewById(R.id.imgProfile);
        }
    }
}
