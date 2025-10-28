package com.example.crowdfundingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class NavigationPage extends AppCompatActivity {
    public static final String CATEGORY_KEY = "selected_category";
    private ImageButton backBtn;
    private Button notificationBtn, setting, guidelines, faq, joinCommunity, suppoerDevelopers;
    private CardView social,medical,education,old_age,start_ups,research, funeral;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.navigation_page);

        backBtn = findViewById(R.id.back_button);
        backBtn.setOnClickListener(v -> {
            finish();
        });
        social = findViewById(R.id.social);
        medical = findViewById(R.id.medical);
        education = findViewById(R.id.education);
        old_age= findViewById(R.id.old_age);
        start_ups = findViewById(R.id.start_ups);
        research = findViewById(R.id.research);
        funeral = findViewById(R.id.funeral);
        social.setOnClickListener(v -> navigateToSearchPage("social"));
        medical.setOnClickListener(v -> navigateToSearchPage("medical"));
        education.setOnClickListener(v -> navigateToSearchPage("education"));
        old_age.setOnClickListener(v -> navigateToSearchPage("old age"));
        start_ups.setOnClickListener(v -> navigateToSearchPage("start ups"));
        research.setOnClickListener(v -> navigateToSearchPage("research"));
        funeral.setOnClickListener(v -> navigateToSearchPage("funeral"));

        notificationBtn=findViewById(R.id.notificationBtn);
        notificationBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, Notification.class);
            startActivity(intent);
        });

        setting = findViewById(R.id.settingsBtn);
        setting.setOnClickListener(v -> {
            Intent intent = new Intent(this, Setting_page.class);
            startActivity(intent);
        });

        guidelines = findViewById(R.id.guidelines);
        guidelines.setOnClickListener(v -> {
            Intent intent = new Intent(this, Guidelines_page.class);
            startActivity(intent);
        });

        faq = findViewById(R.id.faq);
        faq.setOnClickListener(v -> {
            Intent intent = new Intent(this, FAQs.class);
            startActivity(intent);
        });

        joinCommunity = findViewById(R.id.joinCommunity);
        joinCommunity.setOnClickListener(v -> {
            Intent intent = new Intent(this, JoinCommunity.class);
            startActivity(intent);
        });

        suppoerDevelopers = findViewById(R.id.supportDevelopers);
        suppoerDevelopers.setOnClickListener(v -> {
            Intent intent = new Intent(this, SupportDevelopers.class);
            startActivity(intent);
        });
    }
    private void navigateToSearchPage(String category) {
        Intent intent = new Intent(NavigationPage.this, search_page.class);
        intent.putExtra(CATEGORY_KEY, category);
        startActivity(intent);
    }
}