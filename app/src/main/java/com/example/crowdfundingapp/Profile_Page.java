package com.example.crowdfundingapp;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class Profile_Page extends AppCompatActivity {
    private TextView username, location, number;
    private ImageButton backbtn,logoutBtn;
    private FirebaseAuth mAuth;

    private RecyclerView campaignsRecyclerView;
    private MyAdapter campaignAdapter;
    private List<DataModel> campaignList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        mAuth = FirebaseAuth.getInstance();

        db = FirebaseFirestore.getInstance();
        campaignsRecyclerView = findViewById(R.id.recycler_view);
        campaignsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        number = findViewById(R.id.campaign_created_number);

        campaignList = new ArrayList<>();
        campaignAdapter = new MyAdapter(campaignList,campaign -> {

            showCampaignDetailsDialog(campaign);

        });
        campaignsRecyclerView.setAdapter(campaignAdapter);

        logoutBtn = findViewById(R.id.logoutBtn);
        logoutBtn.setOnClickListener(v -> {
            logout();
        });
        // Corrected: Initialize views before calling methods that might depend on them.
        backbtn = findViewById(R.id.back_button);
        backbtn.setOnClickListener(v -> {
            finish();
        });

        // Now, fetch the data.
        fetchUserCampaigns();
        fetchUserData();
    }

    private void logout() {
        // Inside your logout button's onClickListener
        FirebaseAuth.getInstance().signOut();

        // After signing out, navigate the user back to the login screen
        Intent intent = new Intent(Profile_Page.this, Login.class);

        // Clear the back stack to prevent the user from navigating back to the previous activity
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Optional: closes the current activity
    }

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

    private void fetchUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String uid = user.getUid();

            // Reference the "users" collection and get the document for the current user's UID
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {

                        if (documentSnapshot.exists()) {
                            // Document exists, retrieve the data
                            String userName = documentSnapshot.getString("name"); // Assumes the field is named "name"
                            String userGewog = documentSnapshot.getString("gewog");
                            String userDzongkhag = documentSnapshot.getString("dzongkhag");
                            // Assumes the field is named "location"

                            // Update your TextViews with the retrieved data
                            username = findViewById(R.id.username);
                            location = findViewById(R.id.location);


                            if (username != null && userName != null) {
                                username.setText(userName);
                            }
                            if (location != null && userGewog != null) {
                                location.setText(userGewog+','+userDzongkhag);
                            }
                        } else {
                            // Document does not exist, log a warning and inform the user
                            Log.w("Profile_Page", "User data document not found.");
                            Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Handle any errors that occur during the query
                        Log.e("Profile_Page", "Error fetching user data", e);
                        Toast.makeText(this, "Failed to load user data.", Toast.LENGTH_SHORT).show();
                    });
        } else {
            // User is not logged in
            Log.d("Profile_Page", "No user is currently logged in.");
        }
    }

    private void fetchUserCampaigns() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            db.collection("campaigns")
                    .whereEqualTo("userId", uid)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            campaignList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                DataModel campaign = document.toObject(DataModel.class);
                                campaign.setDocumentId(document.getId());
                                campaignList.add(campaign);
                            }
                            campaignAdapter.notifyDataSetChanged();
                        } else {
                            // Corrected: Log the actual error for debugging
                            Log.e("Profile_Page", "Error getting user campaigns.", task.getException());
                            // And provide user-friendly feedback
                            Toast.makeText(this, "Failed to load campaigns.", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
        else {
            // This is correct, it handles the case where no user is logged in
            Toast.makeText(this, "You must be logged in to view your campaigns.", Toast.LENGTH_SHORT).show();
        }
    }
}