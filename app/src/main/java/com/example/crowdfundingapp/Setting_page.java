package com.example.crowdfundingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Setting_page extends AppCompatActivity {
    private ImageButton backbtn;
    private  FirebaseUser user;
    private String userid;
    private Button profilesetting,changePasswordBtn;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_setting_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        changePasswordBtn = findViewById(R.id.changePasswordBtn);
        changePasswordBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordPage.class);
            startActivity(intent);
        });

        profilesetting = findViewById(R.id.profilesettingbtn);
        profilesetting.setOnClickListener(v -> {
            Intent intent = new Intent(this, profileSettingPage.class);
            startActivity(intent);
        });

        user = FirebaseAuth.getInstance().getCurrentUser();
        if(user != null){
            userid = user.getUid();
        }
        backbtn = findViewById(R.id.backBtn);
        backbtn.setOnClickListener(v -> {
            finish();
        });
    }
}