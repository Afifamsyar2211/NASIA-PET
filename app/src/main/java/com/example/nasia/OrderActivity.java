package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private RecyclerView rvOrderItems;
    private OrderDetailAdapter adapter;
    private List<OrderItem> orderItemList;
    private TextView txtSubtotal, txtDiscountAmount, txtFinalAmount, txtEmpty;
    private EditText etVoucherInput;
    private Button btnPayCheckout, btnApplyVoucher;
    private LinearLayout layoutDiscount;
    private List<String> orderIds = new ArrayList<>();
    private ListenerRegistration orderListener;
    
    private double currentSubtotal = 0.0;
    private double currentDiscount = 0.0;
    private String currentVoucherId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rvOrderItems = findViewById(R.id.rvOrderItems);
        txtSubtotal = findViewById(R.id.txtTotalOrderAmount);
        txtDiscountAmount = findViewById(R.id.txtDiscountAmount);
        txtFinalAmount = findViewById(R.id.txtFinalAmount);
        txtEmpty = findViewById(R.id.txtEmpty);
        etVoucherInput = findViewById(R.id.etVoucherInput);
        btnPayCheckout = findViewById(R.id.btnPayCheckout);
        btnApplyVoucher = findViewById(R.id.btnApplyVoucher);
        layoutDiscount = findViewById(R.id.layoutDiscount);

        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        orderItemList = new ArrayList<>();
        adapter = new OrderDetailAdapter(this, orderItemList, false);
        rvOrderItems.setAdapter(adapter);

        findViewById(R.id.btnOrderLogout).setOnClickListener(v -> showLogoutDialog());
        btnPayCheckout.setOnClickListener(v -> showCheckoutDialog());
        btnApplyVoucher.setOnClickListener(v -> applyVoucher());

        loadOrderCart();
        setupBottomNavigation();
    }

    private void loadOrderCart() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();
        
        orderListener = db.collection("order")
                .whereEqualTo("customer_id", uid)
                .whereEqualTo("status", "pending")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value == null || value.isEmpty()) {
                        showEmptyState();
                        return;
                    }

                    orderItemList.clear();
                    orderIds.clear();
                    currentSubtotal = 0;

                    for (DocumentSnapshot orderDoc : value.getDocuments()) {
                        String orderId = orderDoc.getId();
                        orderIds.add(orderId);
                        Double amount = orderDoc.getDouble("total_amount");
                        currentSubtotal += (amount != null ? amount : 0);

                        fetchSubCollection(orderId, "buy_pet", "Buy Pet");
                        fetchSubCollection(orderId, "rent_pet", "Rent Pet");
                        fetchSubCollection(orderId, "buy_product", "Buy Product");
                    }
                    
                    updateAmountUI();
                    txtEmpty.setVisibility(orderItemList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    private void fetchSubCollection(String orderId, String collName, String label) {
        db.collection("order").document(orderId).collection(collName).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String tempItemId = doc.getString("pet_id");
                        if (tempItemId == null) tempItemId = doc.getString("product_id");
                        
                        if (tempItemId == null) continue;

                        final String finalItemId = tempItemId;
                        final double finalPrice = doc.getDouble("total_price") != null ? doc.getDouble("total_price") : 0.0;
                        final int finalQty = doc.getLong("quantity") != null ? doc.getLong("quantity").intValue() : 1;
                        
                        String details = "";
                        if (collName.equals("rent_pet")) {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM", Locale.getDefault());
                            if (doc.getTimestamp("rent_start_date") != null && doc.getTimestamp("rent_end_date") != null) {
                                details = "Rent: " + sdf.format(doc.getTimestamp("rent_start_date").toDate()) + 
                                          " - " + sdf.format(doc.getTimestamp("rent_end_date").toDate());
                            }
                        } else if (collName.equals("buy_product")) {
                            details = "Quantity: " + finalQty;
                        } else {
                            details = "Purchase";
                        }

                        String itemColl = collName.contains("product") ? "products" : "pets";
                        final String finalDetails = details;
                        final String finalDocId = doc.getId();
                        final String finalOrderId = orderId;
                        final String finalLabel = label;
                        
                        db.collection(itemColl).document(finalItemId).get().addOnSuccessListener(itemDoc -> {
                            String name = itemDoc.exists() ? itemDoc.getString("name") : "Unknown Item";
                            
                            boolean exists = false;
                            for (OrderItem existing : orderItemList) {
                                if (existing.getId().equals(finalDocId)) {
                                    exists = true;
                                    break;
                                }
                            }
                            
                            if (!exists) {
                                orderItemList.add(new OrderItem(finalDocId, finalOrderId, finalItemId, name, finalLabel, finalPrice, finalQty, finalDetails));
                                adapter.notifyDataSetChanged();
                                txtEmpty.setVisibility(View.GONE);
                            }
                        });
                    }
                });
    }

    private void applyVoucher() {
        String code = etVoucherInput.getText().toString().trim();
        if (TextUtils.isEmpty(code)) {
            Toast.makeText(this, "Please enter a voucher code", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();

        // 1. Check if user already used this voucher
        db.collection("users").document(uid).collection("used_vouchers").document(code).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Toast.makeText(this, "You have already used this voucher!", Toast.LENGTH_SHORT).show();
                    } else {
                        // 2. Validate voucher exists
                        db.collection("voucher").whereEqualTo("code", code).get()
                                .addOnSuccessListener(queryDocumentSnapshots -> {
                                    if (!queryDocumentSnapshots.isEmpty()) {
                                        DocumentSnapshot voucherDoc = queryDocumentSnapshots.getDocuments().get(0);
                                        Long amount = voucherDoc.getLong("discount_amount");
                                        if (amount != null) {
                                            currentDiscount = amount.doubleValue();
                                            currentVoucherId = code; // Using code as ID for simplicity in used_vouchers
                                            layoutDiscount.setVisibility(View.VISIBLE);
                                            txtDiscountAmount.setText("- RM " + String.format("%.2f", currentDiscount));
                                            updateAmountUI();
                                            Toast.makeText(this, "Voucher Applied!", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        Toast.makeText(this, "Invalid voucher code", Toast.LENGTH_SHORT).show();
                                        currentDiscount = 0.0;
                                        currentVoucherId = null;
                                        layoutDiscount.setVisibility(View.GONE);
                                        updateAmountUI();
                                    }
                                });
                    }
                });
    }

    private void updateAmountUI() {
        txtSubtotal.setText(String.format("RM %.2f", currentSubtotal));
        double finalTotal = Math.max(0, currentSubtotal - currentDiscount);
        txtFinalAmount.setText(String.format("RM %.2f", finalTotal));
    }

    private void showCheckoutDialog() {
        if (orderIds.isEmpty() || orderItemList.isEmpty()) {
            Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_checkout, null);
        EditText etCard = view.findViewById(R.id.etCardNumber);
        Button btnConfirm = view.findViewById(R.id.btnConfirmPayment);
        Button btnCancel = view.findViewById(R.id.btnCancelPayment);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnConfirm.setOnClickListener(v -> {
            if (etCard.getText().toString().length() < 16) {
                Toast.makeText(this, "Enter valid card details", Toast.LENGTH_SHORT).show();
                return;
            }
            finalizePayment(dialog);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void finalizePayment(AlertDialog dialog) {
        final double discountToApply = currentDiscount;
        final double subtotalAtPayment = currentSubtotal;
        final String voucherUsed = currentVoucherId;
        final String uid = mAuth.getCurrentUser().getUid();

        // 1. Mark orders as completed
        for (String id : orderIds) {
            db.collection("order").document(id).get().addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    Double itemSubtotal = doc.getDouble("total_amount");
                    if (itemSubtotal == null) itemSubtotal = 0.0;
                    
                    double discountPortion = 0;
                    if (subtotalAtPayment > 0) {
                        discountPortion = (itemSubtotal / subtotalAtPayment) * discountToApply;
                    }
                    double amountPaid = Math.max(0, itemSubtotal - discountPortion);
                    
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("status", "completed");
                    updates.put("amount_paid", amountPaid);
                    
                    db.collection("order").document(id).update(updates);
                }
            });
        }

        // 2. Mark voucher as used for this user
        if (voucherUsed != null) {
            Map<String, Object> usedVoucher = new HashMap<>();
            usedVoucher.put("timestamp", FieldValue.serverTimestamp());
            db.collection("users").document(uid).collection("used_vouchers").document(voucherUsed).set(usedVoucher);
        }
        
        Toast.makeText(this, "Payment Successful!", Toast.LENGTH_LONG).show();
        showEmptyState();
        if (dialog != null) dialog.dismiss();
    }

    private void showEmptyState() {
        txtEmpty.setVisibility(View.VISIBLE);
        txtSubtotal.setText("RM 0.00");
        txtFinalAmount.setText("RM 0.00");
        layoutDiscount.setVisibility(View.GONE);
        orderItemList.clear();
        orderIds.clear();
        currentSubtotal = 0.0;
        currentDiscount = 0.0;
        currentVoucherId = null;
        adapter.notifyDataSetChanged();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this).setTitle("Logout").setMessage("Are you sure?")
                .setPositiveButton("Yes", (d, which) -> {
                    mAuth.signOut();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                }).setNegativeButton("No", null).show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.navHome).setOnClickListener(v -> startActivity(new Intent(this, UserDashboardActivity.class)));
        findViewById(R.id.navShop).setOnClickListener(v -> startActivity(new Intent(this, ShopActivity.class)));
        findViewById(R.id.navPet).setOnClickListener(v -> startActivity(new Intent(this, PetActivity.class)));
        findViewById(R.id.navHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.navSetting).setOnClickListener(v -> startActivity(new Intent(this, SettingActivity.class)));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (orderListener != null) orderListener.remove();
    }
}
