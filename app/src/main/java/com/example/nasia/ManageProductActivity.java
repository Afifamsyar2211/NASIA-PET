package com.example.nasia;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ManageProductActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private ProductAdapter adapter;
    private List<Product> productList;
    private List<Product> fullProductList;
    private ListenerRegistration listener;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_product);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        firestore = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = findViewById(R.id.recyclerProducts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        productList = new ArrayList<>();
        fullProductList = new ArrayList<>();
        adapter = new ProductAdapter(this, productList);
        recyclerView.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterProducts(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddProduct).setOnClickListener(v -> showAddProductDialog());

        fetchProducts();
    }

    private void fetchProducts() {
        listener = firestore.collection("products")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) {
                        Toast.makeText(this, "Failed to load products", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    fullProductList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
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
            String name = p.getName() != null ? p.getName().toLowerCase() : "";
            String category = p.getCategory() != null ? p.getCategory().toLowerCase() : "";
            if (lowerQuery.isEmpty() || name.contains(lowerQuery) || category.contains(lowerQuery)) {
                productList.add(p);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showAddProductDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);

        EditText etName = view.findViewById(R.id.etProductName);
        EditText etCategory = view.findViewById(R.id.etProductCategory);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        EditText etQuantity = view.findViewById(R.id.etProductQuantity);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnSave.setEnabled(false);
        btnSave.setAlpha(0.5f);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean ready =
                        !etName.getText().toString().trim().isEmpty() &&
                                !etCategory.getText().toString().trim().isEmpty() &&
                                !etPrice.getText().toString().trim().isEmpty() &&
                                !etQuantity.getText().toString().trim().isEmpty();

                btnSave.setEnabled(ready);
                btnSave.setAlpha(ready ? 1f : 0.5f);
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        etName.addTextChangedListener(watcher);
        etCategory.addTextChangedListener(watcher);
        etPrice.addTextChangedListener(watcher);
        etQuantity.addTextChangedListener(watcher);

        btnSave.setOnClickListener(v -> {
            try {
                String id = firestore.collection("products").document().getId();
                Product product = new Product(
                        id,
                        etName.getText().toString().trim(),
                        etCategory.getText().toString().trim(),
                        Double.parseDouble(etPrice.getText().toString().trim()),
                        Integer.parseInt(etQuantity.getText().toString().trim())
                );

                firestore.collection("products")
                        .document(id)
                        .set(product)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Product added", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        });

            } catch (Exception e) {
                Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) listener.remove();
    }
}
