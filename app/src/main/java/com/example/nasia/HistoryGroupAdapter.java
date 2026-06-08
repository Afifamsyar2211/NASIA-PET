package com.example.nasia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class HistoryGroupAdapter extends RecyclerView.Adapter<HistoryGroupAdapter.ViewHolder> {

    private Context context;
    private List<HistoryOrderGroup> groupList;

    public HistoryGroupAdapter(Context context, List<HistoryOrderGroup> groupList) {
        this.context = context;
        this.groupList = groupList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_group, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryOrderGroup group = groupList.get(position);
        
        holder.txtHeader.setText("Order #" + group.getOrderId().substring(0, Math.min(group.getOrderId().length(), 8)).toUpperCase());
        holder.txtStatus.setText(group.getStatus().toUpperCase());
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.txtDate.setText("Date: " + (group.getOrderDate() != null ? sdf.format(group.getOrderDate()) : "N/A"));
        
        holder.txtTotal.setText("RM " + String.format("%.2f", group.getTotalAmount()));
        holder.txtAmountPaid.setText("RM " + String.format("%.2f", group.getAmountPaid()));

        // Status coloring
        if (group.getStatus().equalsIgnoreCase("completed") || group.getStatus().equalsIgnoreCase("paid")) {
            holder.txtStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
            holder.txtStatus.setBackgroundColor(0xFFE8F5E9);
        } else {
            holder.txtStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
            holder.txtStatus.setBackgroundColor(0xFFFFF3E0);
        }

        // Add items dynamically to the container
        holder.itemsContainer.removeAllViews();
        for (OrderItem item : group.getItems()) {
            View itemView = LayoutInflater.from(context).inflate(R.layout.item_order_detail, holder.itemsContainer, false);
            
            TextView name = itemView.findViewById(R.id.txtItemName);
            TextView type = itemView.findViewById(R.id.txtItemType);
            TextView details = itemView.findViewById(R.id.txtItemDetails);
            TextView price = itemView.findViewById(R.id.txtItemPrice);
            
            name.setText(item.getItemName());
            type.setText(item.getType());
            details.setText(item.getDetails());
            price.setText("RM " + String.format("%.2f", item.getTotalPrice()));
            
            // Remove margin/elevation from nested items for cleaner look
            if (itemView instanceof androidx.cardview.widget.CardView) {
                ((androidx.cardview.widget.CardView) itemView).setCardElevation(0);
                ((androidx.cardview.widget.CardView) itemView).setRadius(0);
            }
            
            holder.itemsContainer.addView(itemView);
        }
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtHeader, txtStatus, txtDate, txtTotal, txtAmountPaid;
        LinearLayout itemsContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtHeader = itemView.findViewById(R.id.txtOrderHeader);
            txtStatus = itemView.findViewById(R.id.txtOrderStatus);
            txtDate = itemView.findViewById(R.id.txtOrderDate);
            txtTotal = itemView.findViewById(R.id.txtGroupTotal);
            txtAmountPaid = itemView.findViewById(R.id.txtGroupAmountPaid);
            itemsContainer = itemView.findViewById(R.id.itemsContainer);
        }
    }
}
