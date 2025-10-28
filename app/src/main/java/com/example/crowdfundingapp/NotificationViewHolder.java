package com.example.crowdfundingapp;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

public class NotificationViewHolder extends RecyclerView.ViewHolder {
    public ImageView iconImage;
    public TextView titleText;
    public TextView descriptionText;
    public TextView timeAgoText;
    public ImageView arrowIcon;
    public TextView newLabelText;

    public NotificationViewHolder(View itemView) {
        super(itemView);
        iconImage = itemView.findViewById(R.id.icon_image);
        titleText = itemView.findViewById(R.id.title_text);
        descriptionText = itemView.findViewById(R.id.description_text);
        timeAgoText = itemView.findViewById(R.id.time_ago_text);
        arrowIcon = itemView.findViewById(R.id.arrow_icon);
        newLabelText = itemView.findViewById(R.id.new_label_text);
    }
}