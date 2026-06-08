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

public class ManageVouchersActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private VoucherAdapter adapter;
    private List<Voucher> voucherList;
    private List<Voucher> fullVoucherList;
    private ListenerRegistration listener;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_vouchers);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        firestore = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = findViewById(R.id.recyclerVouchers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        voucherList = new ArrayList<>();
        fullVoucherList = new ArrayList<>();
        adapter = new VoucherAdapter(this, voucherList);
        recyclerView.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterVouchers(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddVoucher).setOnClickListener(v -> showAddVoucherDialog());

        fetchVouchers();
    }

    private void fetchVouchers() {
        listener = firestore.collection("voucher")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) {
                        Toast.makeText(this, "Failed to load vouchers", Toast.LENGTH_SHORT).show();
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
            String name = v.getName() != null ? v.getName().toLowerCase() : "";
            String code = v.getCode() != null ? v.getCode().toLowerCase() : "";
            if (lowerQuery.isEmpty() || name.contains(lowerQuery) || code.contains(lowerQuery)) {
                voucherList.add(v);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showAddVoucherDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_voucher, null);

        EditText etName = view.findViewById(R.id.etVoucherName);
        EditText etCode = view.findViewById(R.id.etVoucherCode);
        EditText etDiscount = view.findViewById(R.id.etDiscountAmount);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnSave.setOnClickListener(v -> {
            try {
                String name = etName.getText().toString().trim();
                String code = etCode.getText().toString().trim();
                String discountStr = etDiscount.getText().toString().trim();

                if (name.isEmpty() || code.isEmpty() || discountStr.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                int discount = Integer.parseInt(discountStr);
                String id = firestore.collection("voucher").document().getId();
                Voucher voucher = new Voucher(id, name, code, discount);

                firestore.collection("voucher")
                        .document(id)
                        .set(voucher)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Voucher added", Toast.LENGTH_SHORT).show();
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
