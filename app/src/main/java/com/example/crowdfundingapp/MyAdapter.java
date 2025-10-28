package com.example.crowdfundingapp;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.CampaignViewHolder> {
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();


    // Define an interface for click events on the entire item
    public interface OnItemClickListener {
        void onItemClick(DataModel campaign);
    }

    private List<DataModel> campaignList;
    private OnItemClickListener listener; // Store the listener

    // Updated constructor to accept the click listener
    public MyAdapter(List<DataModel> campaignList, OnItemClickListener listener) {
        this.campaignList = campaignList;
        this.listener = listener;
    }

    @NonNull
    @Override
    // view creation
    public CampaignViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_donation, parent, false);
        return new CampaignViewHolder(view);
    }

    // data injection
    @Override
    public void onBindViewHolder(@NonNull CampaignViewHolder holder, int position) {
        DataModel campaign = campaignList.get(position);

        // Set the click listener for the entire item view
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(campaign);
            }
        });

        holder.titleTextView.setText(campaign.getTitle());

        String desc = campaign.getDescription();
        if (desc.length() > 100){
            String truncatedDesc = desc.substring(0, 100) + "...";
            holder.taglineTextView.setText(truncatedDesc);
        }
        else{
            holder.taglineTextView.setText(campaign.getDescription());
        }

        double progress = (double) campaign.getCurrentFunds() / campaign.getFundingGoal();
        int progressPercentage = (int) (progress * 100);
        holder.progressBar.setProgress(progressPercentage);

        holder.category.setText(campaign.getCategory());
        holder.fundsTextView.setText("Current Funds (Nu):" + campaign.getCurrentFunds() + " / " + campaign.getFundingGoal());


        String formattedTime = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                .format(new Date(campaign.getTimestamp()));
        holder.upload_time.setText(formattedTime);

        // ----------------------------------------------------------------------
        // 2. Load User Data (Asynchronous Firestore Lookup)
        // ----------------------------------------------------------------------
        final String creatorId = campaign.getUserId(); // Correctly using getUserId()

        // Set placeholders while data loads
        holder.user_name.setText("Loading...");
        holder.user_location.setText("");

        if (creatorId != null && !creatorId.isEmpty()) {
            // Get the reference to the user's document
            DocumentReference userRef = db.collection("users").document(creatorId);

            // Fetch the user data asynchronously
            userRef.get().addOnSuccessListener(documentSnapshot -> {
                // Check if the ViewHolder is still bound to the same campaign item (to prevent flicker/wrong data)
                if (holder.getAdapterPosition() == position && documentSnapshot.exists()) {
                    // Extract name and location (assuming field names are 'name' and 'dzongkhag')
                    String name = documentSnapshot.getString("name");
                    String dzongkhag = documentSnapshot.getString("dzongkhag");

                    holder.user_name.setText(name != null ? name : "User Name Unavailable");
                    holder.user_location.setText(dzongkhag != null ? dzongkhag : "Location Unavailable");
                }
            }).addOnFailureListener(e -> {
                // Handle lookup error
                holder.user_name.setText("Error Loading User");
                holder.user_location.setText("");
            });
        } else {
            // Case where campaign doesn't have a creator ID
            holder.user_name.setText("System Campaign");
        }

        holder.readMore.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, DelailPage.class);
            intent.putExtra("CAMPAIGN_ID", campaign.getDocumentId());
            context.startActivity(intent);
        });

        // CORRECTED DONATE BUTTON LISTENER:
        holder.donate.setOnClickListener(v -> {
            // Create an Intent to open the Donate activity
            Intent intent = new Intent(v.getContext(), Donate.class);
            intent.putExtra("CAMPAIGN_ID", campaign.getDocumentId());
            // Get the context from the view and start the activity
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return campaignList.size();
    }

    public static class CampaignViewHolder extends RecyclerView.ViewHolder {
        ProgressBar progressBar;
        TextView titleTextView, user_name, user_location, upload_time;
        TextView taglineTextView;
        TextView category;
        TextView fundsTextView;
        Button readMore;
        Button donate;

        public CampaignViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.campaign_title);
            progressBar = itemView.findViewById(R.id.progressBar);
            taglineTextView = itemView.findViewById(R.id.campaign_tagline);
            fundsTextView = itemView.findViewById(R.id.campaign_funds);
            category = itemView.findViewById(R.id.category);
            readMore = itemView.findViewById(R.id.readmore);
            donate = itemView.findViewById(R.id.donate);
            user_name = itemView.findViewById(R.id.user_name);
            user_location = itemView.findViewById(R.id.user_location);
            upload_time = itemView.findViewById(R.id.upload_time);
        }
    }
}