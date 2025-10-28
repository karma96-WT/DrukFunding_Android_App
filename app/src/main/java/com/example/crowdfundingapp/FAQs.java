package com.example.crowdfundingapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class FAQs extends AppCompatActivity {

    private ImageButton cancelBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faqs);

        setupFaqToggle();
        cancelBtn = findViewById(R.id.backBtn);
        cancelBtn.setOnClickListener(v -> {
            finish();
        });
    }

    private void setupFaqToggle() {
        // Iterate through all 10 FAQ items to set up click listeners
        for (int i = 1; i <= 10; i++) {
            // Find the parent layout for each FAQ item
            int faqLayoutId = getResources().getIdentifier("faqItem" + i, "id", getPackageName());
            LinearLayout faqLayout = findViewById(faqLayoutId);

            // Find the answer TextView for each FAQ item
            int answerId = getResources().getIdentifier("answer" + i, "id", getPackageName());
            final TextView answerTextView = findViewById(answerId);

            // Set a click listener on the entire FAQ item layout
            if (faqLayout != null) {
                faqLayout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Toggle the visibility of the answer
                        if (answerTextView.getVisibility() == View.VISIBLE) {
                            answerTextView.setVisibility(View.GONE);
                        } else {
                            answerTextView.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
        }
    }
}
