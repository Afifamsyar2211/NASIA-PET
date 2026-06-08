package com.example.nasia;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
