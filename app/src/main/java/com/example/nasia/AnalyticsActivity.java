package com.example.nasia;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private TextView tvTotalRevenue, tvReportSummary, tvPetValue, tvProductValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        firestore = FirebaseFirestore.getInstance();
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvPetValue = findViewById(R.id.tvPetValue);
        tvProductValue = findViewById(R.id.tvProductValue);
        tvReportSummary = findViewById(R.id.tvReportSummary);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        generateReport();
    }

    private void generateReport() {
        // Query COMPLETED orders to calculate correct revenue
        firestore.collection("order")
                .whereEqualTo("status", "completed")
                .get()
                .addOnSuccessListener(orderSnapshots -> {

                    List<Task<QuerySnapshot>> subTasks = new ArrayList<>();
                    final double[] totalRevenue = {0.0};
                    final double[] petRevenue = {0.0};
                    final double[] productRevenue = {0.0};

                    for (DocumentSnapshot orderDoc : orderSnapshots.getDocuments()) {
                        final String orderId = orderDoc.getId();

                        // 1. Process Pet Sales/Rentals
                        subTasks.add(firestore.collection("order").document(orderId).collection("buy_pet").get()
                                .addOnSuccessListener(snapshots -> {
                                    for (DocumentSnapshot d : snapshots) {
                                        Double p = d.getDouble("total_price");
                                        if (p != null) {
                                            petRevenue[0] += p;
                                            totalRevenue[0] += p;
                                        }
                                    }
                                }));

                        subTasks.add(firestore.collection("order").document(orderId).collection("rent_pet").get()
                                .addOnSuccessListener(snapshots -> {
                                    for (DocumentSnapshot d : snapshots) {
                                        Double p = d.getDouble("total_price");
                                        if (p != null) {
                                            petRevenue[0] += p;
                                            totalRevenue[0] += p;
                                        }
                                    }
                                }));
                        // 2. Process Product Sales
                        subTasks.add(firestore.collection("order").document(orderId).collection("buy_product").get()
                                .addOnSuccessListener(snapshots -> {
                                    for (DocumentSnapshot d : snapshots) {
                                        Double p = d.getDouble("total_price");
                                        if (p != null) {
                                            productRevenue[0] += p;
                                            totalRevenue[0] += p;
                                        }
                                    }
                                }));
                    }

                    // Wait for all sub-collection queries to finish
                    Tasks.whenAllComplete(subTasks).addOnCompleteListener(t -> {
                        fetchInventoryStats(totalRevenue[0], petRevenue[0], productRevenue[0]);
                    });

                }).addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void fetchInventoryStats(double totalRev, double petRev, double prodRev) {
        firestore.collection("pets").get().addOnSuccessListener(petSnapshots -> {
            int available = 0;
            int sold = 0;
            int rented = 0;
            int total = petSnapshots.size();

            for (DocumentSnapshot doc : petSnapshots) {
                String status = doc.getString("status");
                if (status != null) {
                    String s = status.toLowerCase();
                    if (s.equals("available")) available++;
                    else if (s.equals("sold")) sold++;
                    else if (s.equals("rented")) rented++;
                    else available++;
                } else {
                    available++;
                }
            }

            final int finalAvail = available;
            final int finalSold = sold;
            final int finalRent = rented;
            final int finalTotal = total;

            firestore.collection("users").get().addOnSuccessListener(userSnapshots -> {
                int userCount = userSnapshots.size();
                updateUI(totalRev, petRev, prodRev, finalAvail, finalSold, finalRent, finalTotal, userCount);
            });
        });
    }

    private void updateUI(double totalRev, double petRev, double prodRev, int available, int sold, int rented, int total, int userCount) {
        tvTotalRevenue.setText(String.format(Locale.getDefault(), "RM %.2f", totalRev));
        tvPetValue.setText(String.format(Locale.getDefault(), "RM %.2f", petRev));
        tvProductValue.setText(String.format(Locale.getDefault(), "RM %.2f", prodRev));

        StringBuilder report = new StringBuilder();
        report.append("📊 REVENUE ANALYTICS\n");
        report.append(String.format(Locale.getDefault(), "• Total Revenue: RM %.2f\n", totalRev));
        report.append(String.format(Locale.getDefault(), "• Pet Revenue: RM %.2f\n", petRev));
        report.append(String.format(Locale.getDefault(), "• Product Revenue: RM %.2f\n\n", prodRev));

        report.append("📈 PET INVENTORY SUMMARY\n");
        report.append(String.format(Locale.getDefault(), "• Available Pets: %d\n", available));
        report.append(String.format(Locale.getDefault(), "• Sold Pets: %d\n", sold));
        report.append(String.format(Locale.getDefault(), "• Rented Pets: %d\n", rented));
        report.append(String.format(Locale.getDefault(), "• TOTAL PETS: %d\n\n", total));

        report.append("👥 CUSTOMER BASE\n");
        report.append(String.format(Locale.getDefault(), "• Registered Customers: %d\n", userCount));

        tvReportSummary.setText(report.toString());
    }
}