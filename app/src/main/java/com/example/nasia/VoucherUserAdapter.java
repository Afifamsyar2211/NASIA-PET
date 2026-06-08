package com.example.nasia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class VoucherUserAdapter extends RecyclerView.Adapter<VoucherUserAdapter.ViewHolder> {

    private Context context;
    private List<Voucher> voucherList;

    public VoucherUserAdapter(Context context, List<Voucher> voucherList) {
        this.context = context;
        this.voucherList = voucherList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_voucher_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Voucher voucher = voucherList.get(position);
        holder.txtVoucherName.setText(voucher.getName());
        holder.txtDiscount.setText("RM " + voucher.getDiscount_amount() + " off");
        holder.txtCode.setText("CODE: " + voucher.getCode());
    }

    @Override
    public int getItemCount() {
        return voucherList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtVoucherName, txtDiscount, txtCode;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtVoucherName = itemView.findViewById(R.id.txtVoucherName);
            txtDiscount = itemView.findViewById(R.id.txtDiscount);
            txtCode = itemView.findViewById(R.id.txtVoucherCode);
        }
    }
}
