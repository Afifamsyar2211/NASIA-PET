package com.example.nasia;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import de.hdodenhof.circleimageview.CircleImageView;

public class UserDashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView tvUserWelcome, tvUsername, tvUserId;
    private CircleImageView profileImage;
    private View notificationBadge;
    private ListenerRegistration voucherListener, userStatusListener;
    private int currentVoucherCountInDb = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvUserWelcome = findViewById(R.id.tvUserWelcome);
        tvUsername = findViewById(R.id.tvUsername);
        tvUserId = findViewById(R.id.tvUserId);
        profileImage = findViewById(R.id.profileImage);
        notificationBadge = findViewById(R.id.notificationBadge);
        ImageView btnUserLogout = findViewById(R.id.btnUserLogout);
        ImageView btnBell = findViewById(R.id.btnNotificationBell);

        tvUserWelcome.setText("Connecting...");
        tvUsername.setText("Loading...");

        checkUserStatus(); // New: Real-time security check
        loadUserInfo();
        setupDashboardButtons();
        setupBottomNavigation();
        listenForNewVouchers();

        btnUserLogout.setOnClickListener(v -> showLogoutDialog());
        btnBell.setOnClickListener(v -> showVoucherNotification());
    }

    private void checkUserStatus() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        // Listen for deletions or status changes by admin
        userStatusListener = db.collection("users").document(user.getUid())
                .addSnapshotListener((documentSnapshot, e) -> {
                    if (e != null) return;
                    
                    if (documentSnapshot == null || !documentSnapshot.exists()) {
                        // User was deleted by admin!
                        forceLogout("Your account has been deleted by the administrator.");
                    } else {
                        String status = documentSnapshot.getString("status");
                        if (status != null && status.equalsIgnoreCase("inactive")) {
                            forceLogout("Your account has been deactivated.");
                        }
                    }
                });
    }

    private void forceLogout(String message) {
        if (isFinishing()) return;
        mAuth.signOut();
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure for logging out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(UserDashboardActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void listenForNewVouchers() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        voucherListener = db.collection("voucher").addSnapshotListener((value, error) -> {
            if (error != null || value == null) return;

            currentVoucherCountInDb = value.size();
            SharedPreferences prefs = getSharedPreferences("NasiaPrefs", MODE_PRIVATE);
            int lastSeenCount = prefs.getInt("lastSeenVoucherCount_" + uid, 0);

            if (currentVoucherCountInDb > lastSeenCount) {
                notificationBadge.setVisibility(View.VISIBLE);
            } else {
                notificationBadge.setVisibility(View.GONE);
            }
        });
    }

    private void showVoucherNotification() {
        if (notificationBadge.getVisibility() == View.VISIBLE) {
            new AlertDialog.Builder(this)
                    .setTitle("New Voucher Received!")
                    .setMessage("A new voucher has been added for all users! Check your voucher list to see your reward.")
                    .setPositiveButton("View Now", (d, w) -> {
                        markVouchersAsSeen();
                        startActivity(new Intent(this, VoucherActivity.class));
                    })
                    .setNegativeButton("Later", (d, w) -> markVouchersAsSeen())
                    .show();
        } else {
            Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show();
        }
    }

    private void markVouchersAsSeen() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        notificationBadge.setVisibility(View.GONE);
        SharedPreferences prefs = getSharedPreferences("NasiaPrefs", MODE_PRIVATE);
        prefs.edit().putInt("lastSeenVoucherCount_" + uid, currentVoucherCountInDb).apply();
    }

    private void loadUserInfo() {
        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();

            db.collection("users").document(uid).get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            String name = document.getString("name");
                            String email = document.getString("email");
                            String imageUrl = document.getString("profileImageUrl");

                            if (name != null && !name.isEmpty()) {
                                tvUserWelcome.setText("Welcome back, " + name + "!");
                                tvUsername.setText(name.toUpperCase());
                            } else {
                                tvUsername.setText("No Name Found");
                            }

                            tvUserId.setText(email != null ? email : "ID: " + uid.substring(0, 8));

                            if (imageUrl != null && !imageUrl.isEmpty()) {
                                downloadImage(imageUrl);
                            }
                        }
                    });
        }
    }

    private void downloadImage(String urlString) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(5000);
                connection.connect();
                InputStream input = connection.getInputStream();
                Bitmap myBitmap = BitmapFactory.decodeStream(input);

                handler.post(() -> {
                    if (profileImage != null) {
                        profileImage.setImageBitmap(myBitmap);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void setupDashboardButtons() {
        if (findViewById(R.id.btnUserVouchers) != null) {
            findViewById(R.id.btnUserVouchers).setOnClickListener(v -> {
                markVouchersAsSeen();
                startActivity(new Intent(this, VoucherActivity.class));
            });
        }

        if (findViewById(R.id.btnUserOrders) != null) {
            findViewById(R.id.btnUserOrders).setOnClickListener(v ->
                    startActivity(new Intent(this, OrderActivity.class)));
        }
        
        if (findViewById(R.id.btnShopSupplies) != null) {
            findViewById(R.id.btnShopSupplies).setOnClickListener(v ->
                    startActivity(new Intent(this, ShopActivity.class)));
        }
        
        if (findViewById(R.id.btnFindCompanion) != null) {
            findViewById(R.id.btnFindCompanion).setOnClickListener(v ->
                    startActivity(new Intent(this, PetActivity.class)));
        }
    }

    private void setupBottomNavigation() {
        setupNavItem(R.id.navHome, UserDashboardActivity.class);
        setupNavItem(R.id.navShop, ShopActivity.class);
        setupNavItem(R.id.navPet, PetActivity.class);
        setupNavItem(R.id.navHistory, HistoryActivity.class); 
        setupNavItem(R.id.navSetting, SettingActivity.class);
    }

    private void setupNavItem(int viewId, Class<?> activityClass) {
        if (findViewById(viewId) != null) {
            findViewById(viewId).setOnClickListener(v -> {
                if (this.getClass() != activityClass) {
                    startActivity(new Intent(this, activityClass));
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (voucherListener != null) voucherListener.remove();
        if (userStatusListener != null) userStatusListener.remove();
    }
}
