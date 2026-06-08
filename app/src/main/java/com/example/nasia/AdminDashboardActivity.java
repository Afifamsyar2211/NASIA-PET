package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private TextView txtTotalPets, txtActiveUsers;
    private ListenerRegistration petsListener, usersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        firestore = FirebaseFirestore.getInstance();

        txtTotalPets = findViewById(R.id.txtTotalPets);
        txtActiveUsers = findViewById(R.id.txtActiveUsers);

        // Header logout button with confirmation dialog
        ImageView btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Logout")
                        .setMessage("Are you sure for logging out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            FirebaseAuth.getInstance().signOut();
                            startActivity(new Intent(AdminDashboardActivity.this, MainActivity.class));
                            finish();
                        })
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .show();
            });
        }

        // 🐾 Manage Pets
        findViewById(R.id.btnManageProducts).setOnClickListener(v ->
                startActivity(new Intent(this, ManageInventoryActivity.class)));

        // 📦 Manage Products
        findViewById(R.id.btnManagePets).setOnClickListener(v ->
                startActivity(new Intent(this, ManageProductActivity.class)));

        // 👥 Manage Users
        findViewById(R.id.btnManageUsers).setOnClickListener(v ->
                startActivity(new Intent(this, ManageUsersActivity.class)));

        // 🎟️ Manage Vouchers
        findViewById(R.id.btnManageVouchers).setOnClickListener(v ->
                startActivity(new Intent(this, ManageVouchersActivity.class)));

        // 📊 View Reports/Analytics
        findViewById(R.id.btnReports).setOnClickListener(v ->
                startActivity(new Intent(this, AnalyticsActivity.class)));

        listenTotalPets();
        listenActiveUsers();
    }

    private void listenTotalPets() {
        petsListener = firestore.collection("pets")
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots != null) {
                        txtTotalPets.setText(String.valueOf(snapshots.size()));
                    }
                });
    }

    private void listenActiveUsers() {
        usersListener = firestore.collection("users")
                .whereEqualTo("status", "active")
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots != null) {
                        txtActiveUsers.setText(String.valueOf(snapshots.size()));
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (petsListener != null) petsListener.remove();
        if (usersListener != null) usersListener.remove();
    }
}
