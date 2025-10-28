package com.example.crowdfundingapp;

import com.google.firebase.firestore.DocumentId;

public class DataModel {
    @DocumentId
    private String id;
    private String userId;
    private String title;
    private String tagline;
    private String imageURL;
    private String category;
    private String description;
    private int fundingGoal;
    private int durationDays;
    private long timestamp;
    private int currentFunds;
    private String documentId;

    public DataModel() {
        // Public empty constructor needed for Firestore
    }

    // Getters and setters for all fields
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public void setImageURL(String imageURL){
        this.imageURL = imageURL;
    }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getFundingGoal() { return fundingGoal; }
    public String getImageURL() { return imageURL; }
    public void setFundingGoal(int fundingGoal) { this.fundingGoal = fundingGoal; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public int getCurrentFunds() { return currentFunds; }
    public void setCurrentFunds(int currentFunds) { this.currentFunds = currentFunds; }
    public String getDocumentId() {
        return documentId;
    }

    // Setter for the document ID
    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}