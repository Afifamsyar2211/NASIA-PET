package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class SettingActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();

        ImageView btnLogout = findViewById(R.id.btnSettingLogout);
        btnLogout.setOnClickListener(v -> showLogoutDialog());

        // Edit Profile Button Click Listener
        View btnEditProfile = findViewById(R.id.btnEditProfile);
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> {
                startActivity(new Intent(SettingActivity.this, ProfileActivity.class));
            });
        }

        // About Button Click Listener
        View btnAbout = findViewById(R.id.btnAbout);
        if (btnAbout != null) {
            btnAbout.setOnClickListener(v -> {
                startActivity(new Intent(SettingActivity.this, AboutActivity.class));
            });
        }

        // Terms Button Click Listener
        View btnTerms = findViewById(R.id.btnTerms);
        if (btnTerms != null) {
            btnTerms.setOnClickListener(v -> {
                startActivity(new Intent(SettingActivity.this, TermsActivity.class));
            });
        }

        // Privacy Button Click Listener
        View btnPrivacy = findViewById(R.id.btnPrivacy);
        if (btnPrivacy != null) {
            btnPrivacy.setOnClickListener(v -> {
                startActivity(new Intent(SettingActivity.this, PrivacyActivity.class));
            });
        }

        // Rate Button Click Listener
        View btnRate = findViewById(R.id.btnRate);
        if (btnRate != null) {
            btnRate.setOnClickListener(v -> showRatingDialog());
        }

        setupBottomNavigation();
    }

    private void showRatingDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_rating, null);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        Button btnSubmit = view.findViewById(R.id.btnSubmitRating);
        Button btnCancel = view.findViewById(R.id.btnCancelRating);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            if (rating > 0) {
                Toast.makeText(this, "Thank you for rating us " + rating + " stars!", Toast.LENGTH_LONG).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Please select at least 1 star", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure for logging out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.navHome).setOnClickListener(v ->
                startActivity(new Intent(this, UserDashboardActivity.class)));

        findViewById(R.id.navShop).setOnClickListener(v ->
                startActivity(new Intent(this, ShopActivity.class)));

        findViewById(R.id.navPet).setOnClickListener(v ->
                startActivity(new Intent(this, PetActivity.class)));

        findViewById(R.id.navHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        findViewById(R.id.navSetting).setOnClickListener(v -> {});
    }
}
