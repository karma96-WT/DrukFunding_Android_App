package com.example.crowdfundingapp;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class DonationPage extends AppCompatActivity {
    private ShapeableImageView homeIcon,searchIcon, addIcon, profileIcon, moreIcon;
    private Button all, newest, endingsoon;

    private static final String TAG = "MainActivity";
    private RecyclerView campaignsRecyclerView;
    private MyAdapter campaignAdapter;
    private List<DataModel> campaignList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.donation_page);

        db = FirebaseFirestore.getInstance();
        campaignsRecyclerView = findViewById(R.id.donation_recycler_view);
        campaignsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        campaignList = new ArrayList<>();
        campaignAdapter = new MyAdapter(campaignList,campaign -> {showCampaignDetailsDialog(campaign);});

        campaignsRecyclerView.setAdapter(campaignAdapter);

        homeIcon = findViewById(R.id.home_icon);
        searchIcon = findViewById(R.id.search);
        addIcon = findViewById(R.id.add_icon);
        profileIcon = findViewById(R.id.profile_image_view);
        moreIcon = findViewById(R.id.more_navigation);

        all = findViewById(R.id.all_categories_button);
        all.setOnClickListener(v -> {
            fetchCampaigns();
        });

        newest = findViewById(R.id.newest);
        newest.setOnClickListener(v -> {
            fetchNewest();
        });

        endingsoon = findViewById(R.id.endingsoon);
        endingsoon.setOnClickListener(v -> {
            fecthEndingsoon();
        });

        fetchCampaigns();

        homeIcon.setOnClickListener(v -> {
            // Navigate to the Home screen
            navigateToActivity(DonationPage.class, "Home Icon Clicked");
        });

        searchIcon.setOnClickListener(v -> {
            // Navigate to the Search screen
            navigateToActivity(search_page.class, "Search Icon Clicked");
        });

        addIcon.setOnClickListener(v -> {
            // Navigate to the Create Campaign screen
            navigateToActivity(createCampaign.class, "Add Icon Clicked");
        });

        profileIcon.setOnClickListener(v -> {
            // Navigate to the Profile screen
            navigateToActivity(Profile_Page.class, "Profile Icon Clicked");
        });

        moreIcon.setOnClickListener(v -> {
            // Navigate to the More options screen
            navigateToActivity(NavigationPage.class, "More Icon Clicked");
        });
    }

    private void fecthEndingsoon() {
        db.collection("campaigns")
                .whereEqualTo("status", "accepted")
                .orderBy("durationDays")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        campaignList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Convert each document to a DataModel object
                            DataModel campaign = document.toObject(DataModel.class);

                            // Set the unique document ID on the DataModel object
                            campaign.setDocumentId(document.getId());

                            campaignList.add(campaign);
                        }
                        campaignAdapter.notifyDataSetChanged();
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                    }
                });

    }

    private void fetchNewest() {
        db.collection("campaigns")
                .whereEqualTo("status", "accepted")
                .orderBy("timestamp")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        campaignList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Convert each document to a DataModel object
                            DataModel campaign = document.toObject(DataModel.class);

                            // Set the unique document ID on the DataModel object
                            campaign.setDocumentId(document.getId());

                            campaignList.add(campaign);
                        }
                        campaignAdapter.notifyDataSetChanged();
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                    }
                });
    }

    private void navigateToActivity(Class<?> targetActivity, String toastMessage) {
        // Show a Toast message for feedback (can be removed later)
        // Start the new activity
        Intent intent = new Intent(this, targetActivity);
        startActivity(intent);
    }

    private void fetchCampaigns() {
        db.collection("campaigns")
                .whereEqualTo("status", "accepted")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        campaignList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Convert each document to a DataModel object
                            DataModel campaign = document.toObject(DataModel.class);

                            // Set the unique document ID on the DataModel object
                            campaign.setDocumentId(document.getId());

                            campaignList.add(campaign);
                        }
                        campaignAdapter.notifyDataSetChanged();
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                    }
                });
    }

    // Add this method to your DonationPage.java class
    private void showCampaignDetailsDialog(DataModel campaign) {
        // Create a new dialog instance
        Dialog dialog = new Dialog(this);
        // Set the content view to your custom dialog layout
        dialog.setContentView(R.layout.dialog_campaign_details); // You need to create this layout

        // Get references to the views inside the dialog
        TextView titleTextView = dialog.findViewById(R.id.dialog_title_textview);
        TextView descriptionTextView = dialog.findViewById(R.id.dialog_description_textview);
        Button closeButton = dialog.findViewById(R.id.dialog_close_button);

        // Populate the dialog with campaign data
        titleTextView.setText(campaign.getTitle());
        descriptionTextView.setText(campaign.getDescription());

        // Set a click listener to close the dialog
        closeButton.setOnClickListener(v -> dialog.dismiss());
        // Show the dialog
        dialog.show();
    }
}