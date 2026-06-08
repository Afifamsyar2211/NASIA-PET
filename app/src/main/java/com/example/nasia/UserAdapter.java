package com.example.nasia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private final Context context;
    private final List<User> userList;
    private final OnEditClickListener editListener;
    private final OnDeleteClickListener deleteListener;

    // Callback interfaces
    public interface OnEditClickListener {
        void onEdit(User user);
    }

    public interface OnDeleteClickListener {
        void onDelete(User user);
    }

    // Constructor
    public UserAdapter(Context context, List<User> userList,
                       OnEditClickListener editListener,
                       OnDeleteClickListener deleteListener) {
        this.context = context;
        this.userList = userList;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvName.setText(user.getName());
        holder.tvEmail.setText(user.getEmail());
        holder.tvStatus.setText(user.getStatus());

        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) editListener.onEdit(user);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(user);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    // Update adapter list for search
    public void updateList(List<User> newList) {
        userList.clear();
        userList.addAll(newList);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvEmail, tvStatus;
        Button btnEdit, btnDelete;
        CardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.txtName);
            tvEmail = itemView.findViewById(R.id.txtEmail);
            tvStatus = itemView.findViewById(R.id.txtStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            cardView = itemView.findViewById(R.id.cardUser);
        }
    }
}
