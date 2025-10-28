package com.example.crowdfundingapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class createCampaign extends AppCompatActivity {

    private static final String TAG = "CreateCampaignActivity";
    private EditText titleEditText, taglineEditText, categoryEditText, descriptionEditText,
            fundingGoalEditText, campaignDurationEditText;
    private Button submitButton, addMediaButton;
    private ImageView campaignImagePreview;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private FirebaseStorage storage;

    // Define a constant for the default image URL
    private static final String DEFAULT_IMAGE_URL = "https://placehold.co/600x400/2962FF/FFFFFF?text=Campaign+Image";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_campaign);

        // Initialize Firebase instances
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        storage = FirebaseStorage.getInstance();

        // Get references to all UI elements
        titleEditText = findViewById(R.id.edit_text_title);
        taglineEditText = findViewById(R.id.edit_text_tagline);
        categoryEditText = findViewById(R.id.edit_text_category);
        descriptionEditText = findViewById(R.id.edit_text_description);
        fundingGoalEditText = findViewById(R.id.edit_text_funding_goal);
        campaignDurationEditText = findViewById(R.id.edit_text_campaign_duration);
        submitButton = findViewById(R.id.submit_campaign_button);
        addMediaButton = findViewById(R.id.add_media_button);
        campaignImagePreview = findViewById(R.id.campaign_image_preview);

        // Load the default image into the ImageView on creation
        // Note: The addMediaButton will no longer work as it doesn't do anything
        // in this updated code, it's just here for now.
        campaignImagePreview.setImageURI(Uri.parse(DEFAULT_IMAGE_URL));
        campaignImagePreview.setVisibility(View.VISIBLE);

        // Set the click listener for the back button
        View backButton = findViewById(R.id.backBtn);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        // Set the click listener for the submit button
        submitButton.setOnClickListener(v -> submitCampaign());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void submitCampaign() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to create a campaign.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Retrieve values from the EditText fields
        String title = titleEditText.getText().toString().trim();
        String tagline = taglineEditText.getText().toString().trim();
        String category = categoryEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String fundingGoalStr = fundingGoalEditText.getText().toString().trim();
        String durationStr = campaignDurationEditText.getText().toString().trim();

        // Basic input validation
        if (title.isEmpty() || tagline.isEmpty() || category.isEmpty() || description.isEmpty()
                || fundingGoalStr.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int fundingGoal = Integer.parseInt(fundingGoalStr);
            int duration = Integer.parseInt(durationStr);

            // Disable the button to prevent multiple submissions
            submitButton.setEnabled(false);
            Toast.makeText(this, "Submitting campaign...", Toast.LENGTH_SHORT).show();

            // Save the campaign data to Firestore using a default image URL
            saveCampaignToFirestore(title, tagline, category, description, fundingGoal, duration, DEFAULT_IMAGE_URL);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for Funding Goal and Duration.", Toast.LENGTH_SHORT).show();
            Log.w(TAG, "Number format exception", e);
        }
    }

    private void saveCampaignToFirestore(String title, String tagline, String category, String description,
                                         int fundingGoal, int duration, String imageUrl) {

        // Create a map to save to Firestore
        Map<String, Object> campaign = new HashMap<>();
        campaign.put("userId", Objects.requireNonNull(mAuth.getCurrentUser()).getUid());
        campaign.put("title", title);
        campaign.put("tagline", tagline);
        campaign.put("category", category);
        campaign.put("description", description);
        campaign.put("fundingGoal", fundingGoal);
        campaign.put("durationDays", duration);
        campaign.put("imageUrl", imageUrl); // Save the default image URL here
        campaign.put("status", "pending");
        campaign.put("timestamp", System.currentTimeMillis());
        campaign.put("currentFunds", 0); // Initialize current funds to 0

        // Now, save the campaign data to Firestore
        db.collection("campaigns")
                .add(campaign)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Campaign successfully created with ID: " + documentReference.getId());
                    addNotification(documentReference.getId(), title);
                    Toast.makeText(createCampaign.this, "Campaign submitted successfully!", Toast.LENGTH_LONG).show();
                    submitButton.setEnabled(true);
                    finish(); // Close this activity
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding campaign to Firestore", e);
                    Toast.makeText(createCampaign.this, "Failed to submit campaign data.", Toast.LENGTH_LONG).show();
                    submitButton.setEnabled(true);
                });
    }

    private void addNotification(String campaignId, String campaignTitle) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "new_campaign");
        notification.put("message", "A new campaign has been created: " + campaignTitle);
        notification.put("campaignId", campaignId);
        notification.put("timestamp", System.currentTimeMillis());
        notification.put("read", false); // To track if a user has seen it

        db.collection("notifications")
                .add(notification)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Notification successfully added with ID: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding notification", e);
                });
    }
}
