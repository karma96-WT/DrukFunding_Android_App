package com.example.crowdfundingapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException; // Import for better error handling


public class ChangePasswordPage extends AppCompatActivity {
    TextInputEditText currentPasswordEditText, newPasswordEditText, confirmPasswordEditText;
    Button changePasswordButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_change_password_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentPasswordEditText = findViewById(R.id.currentPasswordEditText);
        newPasswordEditText = findViewById(R.id.newPasswordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        changePasswordButton = findViewById(R.id.changePasswordButton);

        changePasswordButton.setOnClickListener(v -> {
            changeUserPassword(); // Correct method name
        });
    }

    private void changeUserPassword() {
        // Read the user input *inside* the click listener, just before use.
        String currentpassword = currentPasswordEditText.getText().toString().trim();
        String newpassword = newPasswordEditText.getText().toString().trim();
        String confirmpassword = confirmPasswordEditText.getText().toString().trim();

        // Check if any fields are empty
        if (currentpassword.isEmpty() || newpassword.isEmpty() || confirmpassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if the new password and confirm password match
        if (!newpassword.equals(confirmpassword)) {
            Toast.makeText(this, "New password and confirmation do not match", Toast.LENGTH_SHORT).show();
            confirmPasswordEditText.setError("Passwords do not match");
            return;
        }

        // Get the current logged-in user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String email = user.getEmail();

            // Create a credential object with the email and current password
            AuthCredential credential = EmailAuthProvider.getCredential(email, currentpassword);

            // Reauthenticate the user with the provided credential
            user.reauthenticate(credential) // Correct method call!
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                // Reauthentication was successful, now update the password
                                user.updatePassword(newpassword)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> updateTask) {
                                                if (updateTask.isSuccessful()) {
                                                    Toast.makeText(ChangePasswordPage.this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                                                    finish(); // Close the activity or navigate back
                                                } else {
                                                    Exception exception = updateTask.getException();

                                                    // Log the full exception for debugging
                                                    Log.e("ChangePassword", "Password update failed.", exception);
                                                    Toast.makeText(ChangePasswordPage.this, "Failed to update password. Please try again.", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                            } else {
                                if (task.getException() instanceof FirebaseAuthInvalidCredentialsException) {
                                    Toast.makeText(ChangePasswordPage.this, "Incorrect current password.", Toast.LENGTH_SHORT).show();
                                    currentPasswordEditText.setError("Incorrect password");
                                } else {
                                    Toast.makeText(ChangePasswordPage.this, "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    });
        }
    }
}