package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        Button btnReady = findViewById(R.id.btnReady);
        btnReady.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SelectionActivity.class));
        });
    }
}