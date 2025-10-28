package com.example.crowdfundingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationViewHolder> {
    private List<NotificationDataModel> notificationList;
    private OnNotificationClickListener listener; // 1. Declare the listener interface

    // Define the interface for click events
    public interface OnNotificationClickListener {
        void onNotificationClick(int position);
    }

    public NotificationsAdapter(List<NotificationDataModel> notificationList, OnNotificationClickListener listener) {
        this.notificationList = notificationList;
        this.listener = listener;
    }

    @Override
    public NotificationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.notification_item_layout, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(NotificationViewHolder holder, int position) {
        NotificationDataModel notification = notificationList.get(position);

        holder.iconImage.setImageResource(R.drawable.notification);
        holder.titleText.setText(notification.getTitle());
        holder.descriptionText.setText(notification.getMessage());

        String timeAgoString = convertTimestampToTimeAgo(notification.getTimestamp());
        holder.timeAgoText.setText(timeAgoString);

        boolean isNew = isNotificationNew(notification.getTimestamp());
        if (isNew) {
            holder.newLabelText.setVisibility(View.VISIBLE);
        } else {
            holder.newLabelText.setVisibility(View.GONE);
        }

        // 3. Set the OnClickListener on the root view of the item
        if (listener != null) {
            holder.itemView.setOnClickListener(v -> listener.onNotificationClick(holder.getAdapterPosition()));
        }
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    private String convertTimestampToTimeAgo(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        if (diff < TimeUnit.MINUTES.toMillis(1)) {
            return "just now";
        } else if (diff < TimeUnit.HOURS.toMillis(1)) {
            return TimeUnit.MILLISECONDS.toMinutes(diff) + "m ago";
        } else if (diff < TimeUnit.DAYS.toMillis(1)) {
            return TimeUnit.MILLISECONDS.toHours(diff) + "h ago";
        } else {
            return TimeUnit.MILLISECONDS.toDays(diff) + "d ago";
        }
    }

    private boolean isNotificationNew(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;
        return diff < TimeUnit.HOURS.toMillis(24);
    }
}