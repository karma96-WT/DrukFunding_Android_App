package com.example.crowdfundingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.w3c.dom.Text;

public class ReadMorePage extends AppCompatActivity {
    private TextView title,description;
    private Button close;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_read_more_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        title=findViewById(R.id.title);
        description = findViewById(R.id.description);
        close = findViewById(R.id.closeBtn);

        Intent intent = getIntent();
        String Strtitle = intent.getStringExtra("Title");
        String Strdescription = intent.getStringExtra("description");

        title.setText(Strtitle);
        description.setText(Strdescription);
        close.setOnClickListener(v -> {
            finish();
        });
    }
}