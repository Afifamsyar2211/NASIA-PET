package com.example.nasia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class VoucherAdapter extends RecyclerView.Adapter<VoucherAdapter.ViewHolder> {

    private Context context;
    private List<Voucher> voucherList;
    private FirebaseFirestore firestore;

    public VoucherAdapter(Context context, List<Voucher> voucherList) {
        this.context = context;
        this.voucherList = voucherList;
        this.firestore = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_voucher, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Voucher voucher = voucherList.get(position);
        holder.txtName.setText(voucher.getName());
        holder.txtCode.setText(voucher.getCode());
        holder.txtDiscount.setText("Discount: " + voucher.getDiscount_amount());

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Voucher")
                    .setMessage("Are you sure you want to delete this voucher?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        firestore.collection("voucher")
                                .document(voucher.getId())
                                .delete()
                                .addOnSuccessListener(unused -> Toast.makeText(context, "Voucher deleted", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return voucherList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtCode, txtDiscount;
        ImageView btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtVoucherName);
            txtCode = itemView.findViewById(R.id.txtVoucherCode);
            txtDiscount = itemView.findViewById(R.id.txtDiscountAmount);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
