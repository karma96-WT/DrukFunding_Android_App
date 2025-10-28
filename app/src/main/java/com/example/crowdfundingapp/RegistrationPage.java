package com.example.crowdfundingapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegistrationPage extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    // Declare Firebase instances
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Declare views
    private EditText nameEditText, dobEditText, cidEditText, numberEditText,
            dzongkhagEditText, gewogEditText, chiwogEditText,
            emailEditText, passwordEditText, reEnterPasswordEditText;
    private Button submitBtn, cancelBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registration_page);

        // Initialize Firebase instances
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Get references to all the views from your XML layout
        nameEditText = findViewById(R.id.name);
        dobEditText = findViewById(R.id.dob);
        cidEditText = findViewById(R.id.cid);
        numberEditText = findViewById(R.id.number);
        dzongkhagEditText = findViewById(R.id.dzongkhag);
        gewogEditText = findViewById(R.id.gewog);
        chiwogEditText = findViewById(R.id.chiwog);
        emailEditText = findViewById(R.id.emial);
        passwordEditText = findViewById(R.id.password);
        reEnterPasswordEditText = findViewById(R.id.re_enter_password);
        submitBtn = findViewById(R.id.submitBtn);
        cancelBtn = findViewById(R.id.cancelBtn);

        // Set up click listener for the Submit button
        submitBtn.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String dob = dobEditText.getText().toString().trim();
            String cid = cidEditText.getText().toString().trim();
            String number = numberEditText.getText().toString().trim();
            String dzongkhag = dzongkhagEditText.getText().toString().trim();
            String gewog = gewogEditText.getText().toString().trim();
            String chiwog = chiwogEditText.getText().toString().trim();
            String username = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String reEnterPassword = reEnterPasswordEditText.getText().toString().trim();

            // Perform basic validation
            if (username.isEmpty() || password.isEmpty() || reEnterPassword.isEmpty() ||
                    name.isEmpty() || dob.isEmpty() || cid.isEmpty() || number.isEmpty() ||
                    dzongkhag.isEmpty() || gewog.isEmpty() || chiwog.isEmpty()) {
                Toast.makeText(RegistrationPage.this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(reEnterPassword)) {
                Toast.makeText(RegistrationPage.this, "Passwords do not match.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Register the user with Firebase Authentication
            mAuth.createUserWithEmailAndPassword(username, password)
                    .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                // User is successfully created, now save additional data to Firestore
                                Log.d(TAG, "createUserWithEmail:success");
                                FirebaseUser user = mAuth.getCurrentUser();
                                String userId = user.getUid();

                                if (userId != null) {
                                    // Create a Map of user data to save
                                    Map<String, Object> userData = new HashMap<>();
                                    userData.put("name", name);
                                    userData.put("dob", dob);
                                    userData.put("cid", cid);
                                    userData.put("phoneNumber", number);
                                    userData.put("dzongkhag", dzongkhag);
                                    userData.put("gewog", gewog);
                                    userData.put("chiwog", chiwog);
                                    userData.put("role","user");

                                    // Save the user data to a Firestore document with the user's UID
                                    db.collection("users").document(userId)
                                            .set(userData)
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void aVoid) {
                                                    Log.d(TAG, "DocumentSnapshot successfully written!");
                                                    Toast.makeText(RegistrationPage.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                                    finish(); // Closes the registration activity
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Log.w(TAG, "Error writing document", e);
                                                    Toast.makeText(RegistrationPage.this, "Registration failed. Error saving data.", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                }
                            } else {
                                // If sign in fails, display a message to the user.
                                Log.w(TAG, "createUserWithEmail:failure", task.getException());
                                Toast.makeText(RegistrationPage.this, "Authentication failed. " + task.getException().getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        });

        // Set up click listener for the Cancel button
        cancelBtn.setOnClickListener(v -> {
            // Clear all EditText fields
            nameEditText.setText("");
            dobEditText.setText("");
            cidEditText.setText("");
            numberEditText.setText("");
            dzongkhagEditText.setText("");
            gewogEditText.setText("");
            chiwogEditText.setText("");
            emailEditText.setText("");
            passwordEditText.setText("");
            reEnterPasswordEditText.setText("");
            finish();
        });
    }
}