package com.example.crowdfundingapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast; // Import Toast for a simple example

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class Notification extends AppCompatActivity implements NotificationsAdapter.OnNotificationClickListener { // 1. Implement the interface

    private static final String TAG = "NotificationActivity";
    private FirebaseFirestore db;
    private RecyclerView recyclerView;
    private NotificationsAdapter adapter;
    private ImageView profile;
    private List<NotificationDataModel> notificationList;
    private ImageButton backBtn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.notifications_recycler_view);
        notificationList = new ArrayList<>();

        // 2. Pass 'this' as the listener to the adapter's constructor
        adapter = new NotificationsAdapter(notificationList, this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> {
            finish();
        });

        profile = findViewById(R.id.profile_image);
        profile.setOnClickListener(v -> {
            finish();
            Intent intent = new Intent(this, Profile_Page.class);
            startActivity(intent);
        });

        // Fetch notifications from Firestore
        fetchNotifications();
    }

    private void fetchNotifications() {
        db.collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, e) -> {
                    if (e != null) {
                        Log.w(TAG, "Listen failed.", e);
                        return;
                    }
                    notificationList.clear();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            NotificationDataModel notification = doc.toObject(NotificationDataModel.class);
                            notificationList.add(notification);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    // 3. Implement the method from the interface
    @Override
    public void onNotificationClick(int position) {
        if (position >= 0 && position < notificationList.size()) {
            NotificationDataModel clickedNotification = notificationList.get(position);

            // Check if the retrieved object is not null
            if (clickedNotification != null) {
                // Check for a null title before using it in the Toast
                String title = (clickedNotification.getTitle() != null) ? clickedNotification.getTitle() : "No Title";
                Toast.makeText(this, "Clicked on: " + title, Toast.LENGTH_SHORT).show();

                String campaignId = clickedNotification.getCampaignId();

                // The rest of your existing logic is already correct
                if (campaignId != null && !campaignId.isEmpty()) {
                    Intent intent = new Intent(this, DelailPage.class);
                    intent.putExtra("CAMPAIGN_ID", campaignId);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Campaign details not available.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}