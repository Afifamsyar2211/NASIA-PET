package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        findViewById(R.id.btnExit).setOnClickListener(v -> finish());
        findViewById(R.id.btnSignIn).setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.equals("admin@gmail.com") && pass.equals("admin")) {
            Toast.makeText(this, "Admin Login Successful!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
            finish();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Logged In Successfully!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, UserDashboardActivity.class));
                finish();
            } else {
                Exception e = task.getException();
                String errorMsg = "Login Failed";

                if (e instanceof FirebaseNetworkException) {
                    errorMsg = "Network Error: Please check your WiFi connection.";
                } else if (e instanceof FirebaseAuthInvalidUserException) {
                    errorMsg = "No account found with this email.";
                } else if (e instanceof FirebaseAuthInvalidCredentialsException) {
                    errorMsg = "Incorrect password or malformed request.";
                } else if (e != null) {
                    errorMsg = e.getMessage();
                }
                
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }
}
