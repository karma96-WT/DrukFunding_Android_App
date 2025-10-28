package com.example.crowdfundingapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AdminPage extends AppCompatActivity {
    private static final String TAG = "AdminActivity";
    private FirebaseFirestore db;
    private RecyclerView campaignsRecyclerView;
    private CampaignsAdapter adapter;
    private List<Campaign> campaignsList;
    private ImageButton backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_page);

        backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> {
            finish();
        });

        // Initialize Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize RecyclerView and its components
        campaignsRecyclerView = findViewById(R.id.campaignsRecyclerView);
        campaignsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        campaignsList = new ArrayList<>();
        adapter = new CampaignsAdapter(campaignsList);
        campaignsRecyclerView.setAdapter(adapter);

        // Fetch pending campaigns from Firestore
        fetchPendingCampaigns();
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Fetch pending campaigns from Firestore whenever the activity resumes
        fetchPendingCampaigns();
    }

    private void fetchPendingCampaigns() {
        // Query the 'campaigns' collection for documents where the 'status' is "pending"
        db.collection("campaigns")
                .whereEqualTo("status", "pending")
                .addSnapshotListener((value, e) -> {
                    if (e != null) {
                        Log.w(TAG, "Listen failed.", e);
                        Toast.makeText(AdminPage.this, "Error loading campaigns.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    campaignsList.clear(); // Clear the list to avoid duplicates
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            // Convert each document to a Campaign object
                            Campaign campaign = doc.toObject(Campaign.class);
                            campaign.setId(doc.getId()); // Store the Firestore document ID
                            campaignsList.add(campaign);
                        }
                    }
                    adapter.notifyDataSetChanged(); // Notify the adapter that the data has changed
                });
    }

    // A simple data model class to represent a campaign
    public static class Campaign {
        private String id;
        private String title;
        private String description;
        private String status;
        // The timestamp field is for ordering purposes. You should add this field
        // when a user creates a new campaign.
        private long timestamp;

        public Campaign() {
            // Public no-argument constructor needed for Firestore
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }

    // The RecyclerView Adapter class
    private class CampaignsAdapter extends RecyclerView.Adapter<CampaignsAdapter.CampaignViewHolder> {
        private final List<Campaign> campaigns;

        public CampaignsAdapter(List<Campaign> campaigns) {
            this.campaigns = campaigns;
        }

        @NonNull
        @Override
        // Creates the visual layout for each list item
        public CampaignViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.campaign_list_item, parent, false);
            return new CampaignViewHolder(view);
        }

        @Override
        // Binds data to a specific position in the list
        public void onBindViewHolder(@NonNull CampaignViewHolder holder, int position) {
            Campaign campaign = campaigns.get(position); // get campaign at this position
            holder.bind(campaign); // Tell ViewHolder to display this campaign's data
        }

        @Override
        public int getItemCount() {
            return campaigns.size();
        } // Tells RecyclerView how many items to display

        // The ViewHolder class to hold the view references
        class CampaignViewHolder extends RecyclerView.ViewHolder {
            private final TextView titleTextView;
            private final TextView descriptionTextView;
            private final Button acceptButton;
            private final Button declineButton;

            public CampaignViewHolder(@NonNull View itemView) {
                super(itemView);
                titleTextView = itemView.findViewById(R.id.campaignTitleTextView);
                descriptionTextView = itemView.findViewById(R.id.campaignDescriptionTextView);
                acceptButton = itemView.findViewById(R.id.acceptButton);
                declineButton = itemView.findViewById(R.id.declineButton);

                itemView.setOnClickListener(v -> {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        // Get the campaign object at the clicked position
                        Campaign clickedCampaign = campaigns.get(position);

                        // Create an Intent to open the DelailPage
                        Intent intent = new Intent(itemView.getContext(),AdminPageDetails.class);

                        // Put the campaign's document ID into the Intent
                        intent.putExtra("CAMPAIGN_ID", clickedCampaign.getId());

                        // Start the new activity
                        itemView.getContext().startActivity(intent);
                    }
                });
            }


            // The bind() method populates the UI with campaign data
            public void bind(final Campaign campaign) {

                titleTextView.setText(campaign.getTitle());

                String desc = campaign.getDescription();
                if (desc.length() > 100) {
                    String truncatedDesc = desc.substring(0, 100) + "...";
                    descriptionTextView.setText(truncatedDesc);
                }
                else{
                        descriptionTextView.setText(campaign.getDescription());
                }


                // Set up the onClick listener for the "Accept" button
                acceptButton.setOnClickListener(v -> updateCampaignStatus(campaign.getId(), "accepted"));

                // Set up the onClick listener for the "Decline" button
                declineButton.setOnClickListener(v -> updateCampaignStatus(campaign.getId(), "declined"));
            }

            private void updateCampaignStatus(String campaignId, String newStatus) {
                db.collection("campaigns").document(campaignId)
                        .update("status", newStatus)
                        .addOnSuccessListener(aVoid -> {
                            Log.d(TAG, "Campaign status updated successfully to " + newStatus);
                            Toast.makeText(AdminPage.this, "Campaign " + newStatus, Toast.LENGTH_SHORT).show();
                            //recreate();
                        })
                        .addOnFailureListener(e -> {
                            Log.w(TAG, "Error updating campaign status", e);
                            Toast.makeText(AdminPage.this, "Failed to update status.", Toast.LENGTH_SHORT).show();
                        });
            }
        }
    }
}
