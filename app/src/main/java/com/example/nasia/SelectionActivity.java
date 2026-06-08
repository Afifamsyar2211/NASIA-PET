package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class SelectionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selection);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        findViewById(R.id.btnSignInChoice).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));

        findViewById(R.id.btnSignUpChoice).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}