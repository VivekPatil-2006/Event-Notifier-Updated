package com.example.eventapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.eventapp.R;
import com.example.eventapp.model.Message;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;
    private final ArrayList<Message> messages;
    private final String myPhone;

    public ChatAdapter(ArrayList<Message> messages, String myPhone) {
        this.messages = messages;
        this.myPhone = myPhone;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getSenderId().equals(myPhone)
                ? VIEW_TYPE_SENT
                : VIEW_TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_sent, parent, false);
            return new SentViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_received, parent, false);
            return new ReceivedViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message msg = messages.get(position);
        String time = formatTimestamp(msg.getTimestamp());

        if (holder instanceof SentViewHolder) {
            bindMessage((SentViewHolder) holder, msg, time);
        } else if (holder instanceof ReceivedViewHolder) {
            bindMessage((ReceivedViewHolder) holder, msg, time);
        }
    }

    private void bindMessage(Object viewHolder, Message msg, String time) {
        if (viewHolder instanceof SentViewHolder) {
            SentViewHolder holder = (SentViewHolder) viewHolder;

            if (msg.getImageUrl() != null && !msg.getImageUrl().isEmpty()) {
                holder.txtMessage.setVisibility(View.GONE);
                holder.imgMessage.setVisibility(View.VISIBLE);
                Glide.with(holder.itemView.getContext())
                        .load(msg.getImageUrl())
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(holder.imgMessage);
            } else {
                holder.txtMessage.setVisibility(View.VISIBLE);
                holder.imgMessage.setVisibility(View.GONE);
                holder.txtMessage.setText(msg.getText());
            }
            holder.txtTime.setText(time);

        } else if (viewHolder instanceof ReceivedViewHolder) {
            ReceivedViewHolder holder = (ReceivedViewHolder) viewHolder;

            if (msg.getImageUrl() != null && !msg.getImageUrl().isEmpty()) {
                holder.txtMessage.setVisibility(View.GONE);
                holder.imgMessage.setVisibility(View.VISIBLE);
                Glide.with(holder.itemView.getContext())
                        .load(msg.getImageUrl())
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(holder.imgMessage);
            } else {
                holder.txtMessage.setVisibility(View.VISIBLE);
                holder.imgMessage.setVisibility(View.GONE);
                holder.txtMessage.setText(msg.getText());
            }
            holder.txtTime.setText(time);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    private String formatTimestamp(Timestamp timestamp) {
        if (timestamp == null) return "";
        return new SimpleDateFormat("hh:mm a", Locale.getDefault())
                .format(timestamp.toDate());
    }

    // ---------- ViewHolders ----------

    static class SentViewHolder extends RecyclerView.ViewHolder {
        TextView txtMessage, txtTime;
        ImageView imgMessage;
        SentViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMessage = itemView.findViewById(R.id.txtMessageSent);
            txtTime = itemView.findViewById(R.id.txtTimeSent);
            imgMessage = itemView.findViewById(R.id.imgMessageSent);
        }
    }

    static class ReceivedViewHolder extends RecyclerView.ViewHolder {
        TextView txtMessage, txtTime;
        ImageView imgMessage;
        ReceivedViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMessage = itemView.findViewById(R.id.txtMessageReceived);
            txtTime = itemView.findViewById(R.id.txtTimeReceived);
            imgMessage = itemView.findViewById(R.id.imgMessageReceived);
        }
    }
}
