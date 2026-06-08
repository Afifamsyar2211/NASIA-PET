package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.List;

public class VoucherActivity extends AppCompatActivity {

    private RecyclerView rvVouchers;
    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;
    private VoucherUserAdapter adapter;
    private List<Voucher> voucherList;
    private List<Voucher> fullVoucherList;
    private ListenerRegistration listener;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voucher);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        rvVouchers = findViewById(R.id.rvVouchers);
        rvVouchers.setLayoutManager(new LinearLayoutManager(this));

        voucherList = new ArrayList<>();
        fullVoucherList = new ArrayList<>();
        adapter = new VoucherUserAdapter(this, voucherList);
        rvVouchers.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearchVoucher);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterVouchers(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnVoucherLogout).setOnClickListener(v -> showLogoutDialog());

        setupBottomNavigation();
        fetchVouchers();
    }

    private void fetchVouchers() {
        listener = firestore.collection("voucher")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) {
                        return;
                    }

                    fullVoucherList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Voucher voucher = doc.toObject(Voucher.class);
                        if (voucher != null) {
                            voucher.setId(doc.getId());
                            fullVoucherList.add(voucher);
                        }
                    }
                    filterVouchers(etSearch.getText().toString());
                });
    }

    private void filterVouchers(String query) {
        voucherList.clear();
        String lowerQuery = query.toLowerCase().trim();
        for (Voucher v : fullVoucherList) {
            if (lowerQuery.isEmpty() || v.getName().toLowerCase().contains(lowerQuery) || 
                v.getCode().toLowerCase().contains(lowerQuery)) {
                voucherList.add(v);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure for logging out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mAuth.signOut();
                    startActivity(new Intent(this, MainActivity.class));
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

        findViewById(R.id.navSetting).setOnClickListener(v ->
                startActivity(new Intent(this, SettingActivity.class)));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) listener.remove();
    }
}
