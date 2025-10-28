package com.example.crowdfundingapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Button getStartedBtn;
    // Duration of the splash screen in milliseconds (3 seconds)
    private static final int SPLASH_SCREEN_TIMEOUT = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        new Handler().postDelayed(() -> {
            // Create an Intent to start the LoginPage
            Intent intent = new Intent(this, Login.class);
            startActivity(intent);

            // Finish the current activity so the user can't go back to it
            finish();
        }, SPLASH_SCREEN_TIMEOUT);

        getStartedBtn = findViewById(R.id.getStartedBtn);
        getStartedBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,Login.class);
            startActivity(intent);
        });

    }
}