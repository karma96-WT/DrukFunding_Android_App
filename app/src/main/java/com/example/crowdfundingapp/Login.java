package com.example.crowdfundingapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class Login extends AppCompatActivity {
    private static final String TAG = "Login"; // Add a tag for Logcat messages
    private Button loginBtn, registerBtn;
    private FirebaseFirestore db;
    private EditText userEmail, userPassword; // Changed from userName to userEmail
    private FirebaseAuth mAuth; // Firebase Authentication instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.login_page);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        loginBtn = findViewById(R.id.LoginBtn);
        registerBtn = findViewById(R.id.registerBtn);
        userEmail = findViewById(R.id.userEmail); // Changed ID to match email input
        userPassword = findViewById(R.id.userPassword);

        loginBtn.setOnClickListener(v -> {
            onLogin();
        });
        registerBtn.setOnClickListener(v -> {
            onRegister();
        });

        // Apply window insets for a full-screen experience
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void onRegister() {
        Intent intent = new Intent(Login.this, RegistrationPage.class);
        startActivity(intent);
    }

    private void onLogin() {
        String email = userEmail.getText().toString().trim();
        String password = userPassword.getText().toString().trim();

        // Check if email and password fields are empty
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email and Password cannot be empty!", Toast.LENGTH_SHORT).show();
            return; // Stop the function if fields are empty
        }

        // Use Firebase Authentication to sign in the user
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        Log.d(TAG, "signInWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        Toast.makeText(Login.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        String UID = user.getUid();

                        // Fetch the user's document from the "users" collection
                        FirebaseFirestore db = FirebaseFirestore.getInstance();
                        db.collection("users").document(UID).get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    if (documentSnapshot.exists()) {
                                        // Get the role from the document
                                        String userRole = documentSnapshot.getString("role");

                                        // Now you can use this role to grant access
                                        handleNavigation(userRole);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    // Handle the error (e.g., show a message to the user)
                                });
                    } else {
                        // If sign in fails, display a message to the user.
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                        Toast.makeText(Login.this, "Authentication failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void handleNavigation(String userRole) {
        if (userRole != null) {
            if (userRole.equals("Admin")) {
                // Navigate to the Admin Dashboard
                Intent intent = new Intent(this, AdminPage.class);
                startActivity(intent);
            } else if (userRole.equals("user")) {
                // Navigate to the regular user's main page
                Intent intent = new Intent(this, DonationPage.class);
                startActivity(intent);
            } else {
                // Handle any other roles or unexpected values
                Toast.makeText(this, "Unknown user role.", Toast.LENGTH_SHORT).show();
            }
            finish(); // Finish the current activity to prevent going back
        }
    }
}
