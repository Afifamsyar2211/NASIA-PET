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

public class ShopActivity extends AppCompatActivity {

    private RecyclerView rvShopProducts;
    private ProductAdapter adapter;
    private List<Product> productList;
    private List<Product> fullProductList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private EditText etSearch;
    private ListenerRegistration listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvShopProducts = findViewById(R.id.rvShopProducts);
        rvShopProducts.setLayoutManager(new LinearLayoutManager(this));
        
        productList = new ArrayList<>();
        fullProductList = new ArrayList<>();
        // Use a flag to indicate this is a shop view (no edit/delete)
        adapter = new ProductAdapter(this, productList, true); 
        rvShopProducts.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterProducts(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        ImageView btnLogout = findViewById(R.id.btnShopLogout);
        btnLogout.setOnClickListener(v -> showLogoutDialog());

        loadProducts();
        setupBottomNavigation();
    }

    private void loadProducts() {
        listener = db.collection("products").addSnapshotListener((value, error) -> {
            if (error != null || value == null) return;
            fullProductList.clear();
            for (DocumentSnapshot doc : value.getDocuments()) {
                Product product = doc.toObject(Product.class);
                if (product != null) {
                    product.setId(doc.getId());
                    fullProductList.add(product);
                }
            }
            filterProducts(etSearch.getText().toString());
        });
    }

    private void filterProducts(String query) {
        productList.clear();
        String lowerQuery = query.toLowerCase().trim();
        for (Product p : fullProductList) {
            if (lowerQuery.isEmpty() || p.getName().toLowerCase().contains(lowerQuery) || 
                p.getCategory().toLowerCase().contains(lowerQuery)) {
                productList.add(p);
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
                    startActivity(new Intent(ShopActivity.this, MainActivity.class));
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.navHome).setOnClickListener(v -> startActivity(new Intent(this, UserDashboardActivity.class)));
        findViewById(R.id.navShop).setOnClickListener(v -> {});
        findViewById(R.id.navPet).setOnClickListener(v -> startActivity(new Intent(this, PetActivity.class)));
        findViewById(R.id.navHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.navSetting).setOnClickListener(v -> startActivity(new Intent(this, SettingActivity.class)));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) listener.remove();
    }
}
