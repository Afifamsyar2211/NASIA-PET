package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private RecyclerView rvOrderGroups;
    private HistoryGroupAdapter adapter;
    private List<HistoryOrderGroup> groupList;
    private TextView txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rvOrderGroups = findViewById(R.id.rvOrderItems); // Reusing ID from layout
        txtEmpty = findViewById(R.id.txtEmpty);

        // Hide payment elements
        View paymentSection = findViewById(R.id.paymentSection);
        if (paymentSection != null) paymentSection.setVisibility(View.GONE);
        
        TextView title = findViewById(R.id.txtOrderTitle);
        if (title != null) title.setText("Transaction History");

        rvOrderGroups.setLayoutManager(new LinearLayoutManager(this));
        groupList = new ArrayList<>();
        adapter = new HistoryGroupAdapter(this, groupList);
        rvOrderGroups.setAdapter(adapter);

        findViewById(R.id.btnHistoryLogout).setOnClickListener(v -> showLogoutDialog());

        loadGroupedHistory();
        setupBottomNavigation();
    }

    private void loadGroupedHistory() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("order")
                .whereEqualTo("customer_id", uid)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value == null || value.isEmpty()) {
                        txtEmpty.setVisibility(View.VISIBLE);
                        groupList.clear();
                        adapter.notifyDataSetChanged();
                        return;
                    }

                    groupList.clear();
                    for (DocumentSnapshot orderDoc : value.getDocuments()) {
                        String orderId = orderDoc.getId();
                        String status = orderDoc.getString("status");
                        if (status == null) status = "pending";
                        
                        Date date = orderDoc.getDate("order_date");
                        double total = orderDoc.getDouble("total_amount") != null ? orderDoc.getDouble("total_amount") : 0.0;
                        double paid = orderDoc.getDouble("amount_paid") != null ? orderDoc.getDouble("amount_paid") : 0.0;

                        HistoryOrderGroup group = new HistoryOrderGroup(orderId, status, date, total, paid);
                        groupList.add(group);
                        
                        // Fetch sub-collections for this specific group
                        fetchGroupItems(group, "buy_pet", "Buy Pet");
                        fetchGroupItems(group, "rent_pet", "Rent Pet");
                        fetchGroupItems(group, "buy_product", "Buy Product");
                    }
                    txtEmpty.setVisibility(groupList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    private void fetchGroupItems(HistoryOrderGroup group, String collName, String label) {
        db.collection("order").document(group.getOrderId()).collection(collName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String itemId = doc.getString("pet_id");
                        if (itemId == null) itemId = doc.getString("product_id");
                        if (itemId == null) continue;

                        double price = doc.getDouble("total_price") != null ? doc.getDouble("total_price") : 0.0;
                        int itemQty = doc.getLong("quantity") != null ? doc.getLong("quantity").intValue() : 1;
                        
                        String details = "";
                        if (collName.equals("rent_pet")) {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM", Locale.getDefault());
                            if (doc.getTimestamp("rent_start_date") != null && doc.getTimestamp("rent_end_date") != null) {
                                details = "Dates: " + sdf.format(doc.getTimestamp("rent_start_date").toDate()) + 
                                          " - " + sdf.format(doc.getTimestamp("rent_end_date").toDate());
                            }
                        } else if (collName.equals("buy_product")) {
                            details = "Quantity: " + itemQty;
                        } else {
                            details = "Purchase";
                        }

                        String itemColl = collName.contains("product") ? "products" : "pets";
                        final String finalDetails = details;
                        final String finalDocId = doc.getId();
                        final String finalItemId = itemId;
                        
                        db.collection(itemColl).document(itemId).get().addOnSuccessListener(itemDoc -> {
                            String name = itemDoc.exists() ? itemDoc.getString("name") : "Item Deleted";
                            
                            // Check if already in group items
                            boolean exists = false;
                            for (OrderItem existing : group.getItems()) {
                                if (existing.getId().equals(finalDocId)) {
                                    exists = true;
                                    break;
                                }
                            }
                            
                            if (!exists) {
                                // FIXED: Matching constructor with 8 arguments
                                group.addItem(new OrderItem(
                                        finalDocId, 
                                        group.getOrderId(), 
                                        finalItemId, 
                                        name, 
                                        label, 
                                        price, 
                                        itemQty, 
                                        finalDetails
                                ));
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (d, which) -> {
                    mAuth.signOut();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.navHome).setOnClickListener(v -> startActivity(new Intent(this, UserDashboardActivity.class)));
        findViewById(R.id.navShop).setOnClickListener(v -> startActivity(new Intent(this, ShopActivity.class)));
        findViewById(R.id.navPet).setOnClickListener(v -> startActivity(new Intent(this, PetActivity.class)));
        findViewById(R.id.navHistory).setOnClickListener(v -> {});
        findViewById(R.id.navSetting).setOnClickListener(v -> startActivity(new Intent(this, SettingActivity.class)));
    }
}
