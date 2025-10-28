package com.example.crowdfundingapp; // REMEMBER TO UPDATE YOUR PACKAGE NAME

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class profileSettingPage extends AppCompatActivity {

    private static final String TAG = "Profile_Page";

    // Firebase instances
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    // UI elements (matching your XML IDs)
    private EditText usernameEdit, cidEditText, phoneEditText, dobEditText,
            dzongkhagEditText, gewogEditText, chiwogEditText;
    private Button saveButton;
    private ImageButton backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure this matches the activity layout name
        setContentView(R.layout.activity_profile_setting_page);

        // 1. Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        // 2. Initialize UI elements
        initializeViews();

        // Check if user is logged in
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_LONG).show();
            // Optionally redirect to login screen
            return;
        }

        // 3. Load existing data on creation
        loadUserData();

        backBtn  = findViewById(R.id.backBtn);

        // 4. Set up listeners
        backBtn.setOnClickListener(v -> finish()); // Go back to the previous activity

        saveButton.setOnClickListener(v -> updateUserData());
    }

    private void initializeViews() {
        // Edit Texts
        usernameEdit = findViewById(R.id.usernameedit);
        cidEditText = findViewById(R.id.cidEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        dobEditText = findViewById(R.id.dobEditText);
        dzongkhagEditText = findViewById(R.id.dzongkhagEditText);
        gewogEditText = findViewById(R.id.gewogEditText);
        chiwogEditText = findViewById(R.id.chiwogEditText);

        // Buttons
        saveButton = findViewById(R.id.saveButton);
        backBtn = findViewById(R.id.backBtn);
    }

    /**
     * Fetches the current user's profile data from Firestore and fills the EditTexts.
     */
    private void loadUserData() {
        String userId = currentUser.getUid();
        DocumentReference userRef = db.collection("users").document(userId);

        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Populate fields with existing data
                usernameEdit.setText(documentSnapshot.getString("name"));
                cidEditText.setText(documentSnapshot.getString("cid"));
                phoneEditText.setText(documentSnapshot.getString("phoneNumber"));
                dobEditText.setText(documentSnapshot.getString("dob"));
                dzongkhagEditText.setText(documentSnapshot.getString("dzongkhag"));
                gewogEditText.setText(documentSnapshot.getString("gewog"));
                chiwogEditText.setText(documentSnapshot.getString("chiwog"));
            } else {
                Log.d(TAG, "No user document found for ID: " + userId);
                Toast.makeText(this, "Profile data not found.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error fetching user data", e);
            Toast.makeText(this, "Error loading profile data.", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateUserData() {
        String userId = currentUser.getUid();
        DocumentReference userRef = db.collection("users").document(userId);

        // 1. Get updated values from EditTexts
        String name = usernameEdit.getText().toString().trim();
        String cid = cidEditText.getText().toString().trim();
        String phoneNumber = phoneEditText.getText().toString().trim();
        String dob = dobEditText.getText().toString().trim();
        String dzongkhag = dzongkhagEditText.getText().toString().trim();
        String gewog = gewogEditText.getText().toString().trim();
        String chiwog = chiwogEditText.getText().toString().trim();

        // 2. Simple Validation (you can add more robust checks)
        if (name.isEmpty() || cid.isEmpty() || phoneNumber.isEmpty()) {
            Toast.makeText(this, "Name, CID, and Phone are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Create a Map of data to update
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("cid", cid);
        updates.put("phoneNumber", phoneNumber);
        updates.put("dob", dob);
        updates.put("dzongkhag", dzongkhag);
        updates.put("gewog", gewog);
        updates.put("chiwog", chiwog);
        // Note: We are not updating the 'role' field as it's typically fixed.

        // 4. Perform the update operation
        userRef.update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(profileSettingPage.this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Close the activity and return to the previous screen
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating document", e);
                    Toast.makeText(profileSettingPage.this, "Update Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}