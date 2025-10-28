package com.example.crowdfundingapp;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class search_page extends AppCompatActivity {
    private String initialCategory;
    private ImageButton backBtn;
    private EditText searchEditText;
    private RecyclerView projectsRecyclerView;
    private MyAdapter campaignAdapter;
    private List<DataModel> originalCampaignList;
    private List<DataModel> filteredCampaignList;
    private FirebaseFirestore db;

    // Category buttons
    private Button allCategoriesButton;
    private Button educationButton;
    private Button funeralButton;
    private Button oldAgeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search_page);

        db = FirebaseFirestore.getInstance();

        // Initialize views
        backBtn = findViewById(R.id.backBtn);
        searchEditText = findViewById(R.id.search_edit_text);
        projectsRecyclerView = findViewById(R.id.projects_recycler_view);

        // Initialize category buttons
        allCategoriesButton = findViewById(R.id.all_categories_button); // You need to add IDs to your XML buttons
        educationButton = findViewById(R.id.education_button);
        funeralButton = findViewById(R.id.funeral_button);
        oldAgeButton = findViewById(R.id.old_age_button);

        // Initialize lists and adapter
        originalCampaignList = new ArrayList<>();
        filteredCampaignList = new ArrayList<>();
        campaignAdapter = new MyAdapter(filteredCampaignList,campaign -> {
            // This is the code that will run when a campaign is clicked in the search results.
            // You can reuse the showCampaignDetailsDialog method you created for the DonationPage.
            // For example:
            showCampaignDetailsDialog(campaign);
        });

        projectsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        projectsRecyclerView.setAdapter(campaignAdapter);

        // Set click listeners
        backBtn.setOnClickListener(v -> finish());
        allCategoriesButton.setOnClickListener(v -> filterByCategory("All catogories"));
        educationButton.setOnClickListener(v -> filterByCategory("education"));
        funeralButton.setOnClickListener(v -> filterByCategory("funeral"));
        oldAgeButton.setOnClickListener(v -> filterByCategory("old age"));

        // Fetch all campaigns initially
        if (getIntent().hasExtra(NavigationPage.CATEGORY_KEY)) {
            initialCategory = getIntent().getStringExtra(NavigationPage.CATEGORY_KEY);
            // Now, filter the campaigns based on this initial category
            filterByCategory(initialCategory);

            // You can also update the search bar to show the category name
            searchEditText.setText(initialCategory);

        } else {
            // If no category was passed, fetch all campaigns as you did before
            fetchAllCampaigns();
        }
        // Set up the listener for the EditText
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                filterCampaigns(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) { }
        });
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

    private void fetchAllCampaigns() {
        db.collection("campaigns")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        originalCampaignList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            DataModel campaign = document.toObject(DataModel.class);
                            campaign.setDocumentId(document.getId());
                            originalCampaignList.add(campaign);
                        }
                        // Initially, show all campaigns
                        filteredCampaignList.clear();
                        filteredCampaignList.addAll(originalCampaignList);
                        campaignAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Failed to load campaigns.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void filterCampaigns(String query) {
        filteredCampaignList.clear();
        if (query.isEmpty()) {
            filteredCampaignList.addAll(originalCampaignList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (DataModel campaign : originalCampaignList) {
                if (campaign.getTitle() != null && campaign.getTitle().toLowerCase().contains(lowerCaseQuery) ||
                        campaign.getCategory() != null && campaign.getCategory().toLowerCase().contains(lowerCaseQuery)) {
                    filteredCampaignList.add(campaign);
                }
            }
        }
        campaignAdapter.notifyDataSetChanged();
    }

    private void filterByCategory(String category) {
        filteredCampaignList.clear();
        if ("All catogories".equals(category)) {
            filteredCampaignList.addAll(originalCampaignList);
        } else {
            for (DataModel campaign : originalCampaignList) {
                if (campaign.getCategory() != null && campaign.getCategory().equals(category)) {
                    filteredCampaignList.add(campaign);
                }
            }
        }
        campaignAdapter.notifyDataSetChanged();
        // You can also clear the search bar if a category button is clicked
    }
}