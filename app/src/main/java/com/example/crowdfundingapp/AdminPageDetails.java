package com.example.crowdfundingapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminPageDetails extends AppCompatActivity {

    private static final String TAG = "AdminPageDetail";
    private TextView titleTextView, taglineTextView, descriptionTextView, fundsTextView, category, durations;
    private ImageView campaignImageView;
    private ProgressBar progressBar;
    private Button decline,accept;

    private FirebaseFirestore db;
    private String campaignId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_page_details);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Get references to UI elements
        titleTextView = findViewById(R.id.detail_title_textview);
        taglineTextView = findViewById(R.id.detail_tagline_textview);
        descriptionTextView = findViewById(R.id.detail_description_textview);
        fundsTextView = findViewById(R.id.detail_funds_textview);
        campaignImageView = findViewById(R.id.detail_image_view);
        progressBar = findViewById(R.id.detail_progress_bar);
        category = findViewById(R.id.category);
        durations = findViewById(R.id.durations);
        decline = findViewById(R.id.decline);
        accept = findViewById(R.id.accept);



        // Get the campaign ID passed from the previous activity
        campaignId = getIntent().getStringExtra("CAMPAIGN_ID");
        if (campaignId == null || campaignId.isEmpty()) {
            Toast.makeText(this, "Campaign ID is missing.", Toast.LENGTH_LONG).show();
            finish(); // Close the activity if no ID is found
            return;
        }

        // Fetch the campaign data from Firestore
        fetchCampaignDetails();

        // You can set the click listener for the donate button here
        accept.setOnClickListener(v -> {
            updateCampaignStatus(campaignId, "accepted");
            finish();
        });

        // Set up the onClick listener for the "Decline" button
        decline.setOnClickListener(v -> {
            updateCampaignStatus(campaignId, "declined");
            finish();
        });
    }

    private void fetchCampaignDetails() {
        // Create a DocumentReference to the specific campaign using its ID
        DocumentReference campaignRef = db.collection("campaigns").document(campaignId);

        campaignRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // The document exists, so convert it to a DataModel object
                DataModel campaign = documentSnapshot.toObject(DataModel.class);
                if (campaign != null) {
                    // Inflate the data into the UI
                    inflateData(campaign);
                }
            } else {
                // Document not found
                Toast.makeText(this, "Campaign not found.", Toast.LENGTH_LONG).show();
                Log.d(TAG, "No such document with ID: " + campaignId);
                finish();
            }
        }).addOnFailureListener(e -> {
            Log.w(TAG, "Error getting campaign document", e);
            Toast.makeText(this, "Failed to load campaign details.", Toast.LENGTH_LONG).show();
            finish();
        });
    }

    private void inflateData(DataModel campaign) {
        // Set the text views with data from the campaign object
        titleTextView.setText(campaign.getTitle());
        taglineTextView.setText(campaign.getTagline());
        descriptionTextView.setText(campaign.getDescription());

        // Update the funding progress
        long currentFunds = campaign.getCurrentFunds();
        long fundingGoal = campaign.getFundingGoal();
        fundsTextView.setText("Current Funds (Nu): " + currentFunds + " / " + fundingGoal);

        // Calculate and set the progress bar
        if (fundingGoal > 0) {
            int progress = (int) ((double) currentFunds / fundingGoal * 100);
            progressBar.setProgress(progress);
        } else {
            progressBar.setProgress(0);
        }

        category.setText("Category: "+campaign.getCategory());
        durations.setText("Days remaining: "+campaign.getDurationDays());

        // Load the campaign image using Glide library
        Glide.with(this)
                .load(campaign.getImageURL())
                .placeholder(R.drawable.homepage_pic) // Placeholder image
                .into(campaignImageView);
    }

    private void updateCampaignStatus(String campaignId, String newStatus) {
        db.collection("campaigns").document(campaignId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Campaign status updated successfully to " + newStatus);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error updating campaign status", e);
                });
    }
}