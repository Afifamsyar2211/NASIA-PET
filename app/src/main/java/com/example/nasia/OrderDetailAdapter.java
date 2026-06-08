package com.example.nasia;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class OrderDetailAdapter extends RecyclerView.Adapter<OrderDetailAdapter.ViewHolder> {

    private Context context;
    private List<OrderItem> orderItems;
    private boolean isHistoryView;

    public OrderDetailAdapter(Context context, List<OrderItem> orderItems) {
        this(context, orderItems, false);
    }

    public OrderDetailAdapter(Context context, List<OrderItem> orderItems, boolean isHistoryView) {
        this.context = context;
        this.orderItems = orderItems;
        this.isHistoryView = isHistoryView;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_detail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderItem item = orderItems.get(position);
        holder.txtName.setText(item.getItemName());
        holder.txtType.setText(item.getType());
        holder.txtDetails.setText(item.getDetails());
        holder.txtPrice.setText("RM " + String.format("%.2f", item.getTotalPrice()));

        if (!isHistoryView) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> showDeleteConfirmation(item));
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    private void showDeleteConfirmation(OrderItem item) {
        new AlertDialog.Builder(context)
                .setTitle("Remove Item")
                .setMessage("Remove " + item.getItemName() + " from order?")
                .setPositiveButton("Remove", (dialog, which) -> deleteItem(item))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(OrderItem item) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        db.collection("order").document(item.getParentOrderId())
                .collection(getCollectionName(item.getType()))
                .document(item.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    if (item.getType().toLowerCase().contains("pet")) {
                        db.collection("pets").document(item.getItemId())
                                .update("status", "available");
                    }

                    db.collection("order").document(item.getParentOrderId()).get().addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            double currentTotal = doc.getDouble("total_amount") != null ? doc.getDouble("total_amount") : 0.0;
                            double newTotal = Math.max(0, currentTotal - item.getTotalPrice());
                            
                            if (newTotal <= 0) {
                                db.collection("order").document(item.getParentOrderId()).delete();
                            } else {
                                db.collection("order").document(item.getParentOrderId())
                                        .update("total_amount", newTotal);
                            }
                        }
                    });

                    Toast.makeText(context, "Item removed", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private String getCollectionName(String type) {
        if (type.equalsIgnoreCase("Buy Pet")) return "buy_pet";
        if (type.equalsIgnoreCase("Rent Pet")) return "rent_pet";
        return "buy_product";
    }

    @Override
    public int getItemCount() {
        return orderItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtType, txtDetails, txtPrice;
        ImageView btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtItemName);
            txtType = itemView.findViewById(R.id.txtItemType);
            txtDetails = itemView.findViewById(R.id.txtItemDetails);
            txtPrice = itemView.findViewById(R.id.txtItemPrice);
            btnDelete = itemView.findViewById(R.id.btnDeleteItem);
        }
    }
}
