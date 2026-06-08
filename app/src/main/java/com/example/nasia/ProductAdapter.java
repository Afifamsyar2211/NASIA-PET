package com.example.nasia;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private Context context;
    private FirebaseFirestore firestore;
    private boolean isShopView;

    public ProductAdapter(Context context, List<Product> productList) {
        this(context, productList, false);
    }

    public ProductAdapter(Context context, List<Product> productList, boolean isShopView) {
        this.context = context;
        this.productList = productList;
        this.firestore = FirebaseFirestore.getInstance();
        this.isShopView = isShopView;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = isShopView ? R.layout.item_shop_product : R.layout.item_product_card;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new ProductViewHolder(view, isShopView);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        if (isShopView) {
            holder.txtProductName.setText(product.getName());
            holder.txtProductCategory.setText("Category: " + product.getCategory());
            holder.txtProductPrice.setText("RM " + String.format("%.2f", product.getPrice()));
            holder.txtShortName.setText(product.getName().substring(0, Math.min(product.getName().length(), 3)));
            
            if (holder.txtProductStock != null) {
                holder.txtProductStock.setText("Stock: " + product.getQuantity());
            }

            if (holder.btnBuy != null) {
                holder.btnBuy.setOnClickListener(v -> {
                    if (product.getQuantity() > 0) {
                        showPurchaseDialog(product);
                    } else {
                        Toast.makeText(context, "Out of Stock", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } else {
            holder.txtName.setText(product.getName());
            holder.txtCategory.setText("Category: " + product.getCategory());
            holder.txtPrice.setText("RM " + String.format("%.2f", product.getPrice()));
            holder.txtQuantity.setText(product.getQuantity() + " units left");
            holder.txtStockStatus.setText(product.getQuantity() > 0 ? "In Stock" : "Out of Stock");

            if (holder.btnDelete != null) {
                holder.btnDelete.setOnClickListener(v -> deleteProduct(product));
            }

            if (holder.btnEdit != null) {
                holder.btnEdit.setOnClickListener(v -> showEditDialog(product));
            }
        }
    }

    private void showPurchaseDialog(Product product) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_product, null);

        EditText etQty = view.findViewById(R.id.etProductQuantity);
        Button btnConfirm = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // UI Setup
        etQty.setHint("Enter Quantity (Stock: " + product.getQuantity() + ")");
        etQty.setText("1");
        btnConfirm.setText("BUY NOW");

        view.findViewById(R.id.etProductName).setVisibility(View.GONE);
        view.findViewById(R.id.etProductCategory).setVisibility(View.GONE);
        view.findViewById(R.id.etProductPrice).setVisibility(View.GONE);

        AlertDialog dialog = new AlertDialog.Builder(context).setView(view).create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnConfirm.setOnClickListener(v -> {
            String qtyStr = etQty.getText().toString().trim();
            if (qtyStr.isEmpty()) return;

            int purchaseQty = Integer.parseInt(qtyStr);

            if (purchaseQty <= 0) {
                Toast.makeText(context, "Please enter a valid quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            if (purchaseQty > product.getQuantity()) {
                Toast.makeText(context, "Not enough stock!", Toast.LENGTH_SHORT).show();
                return;
            }

            double subTotal = product.getPrice() * purchaseQty;
            createOrUpdateProductOrder(product, purchaseQty, subTotal, dialog);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void createOrUpdateProductOrder(Product product, int quantity, double subTotal, AlertDialog dialog) {
        String customerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        firestore.collection("order")
                .whereEqualTo("customer_id", customerId)
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String orderId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        Double currentTotal = queryDocumentSnapshots.getDocuments().get(0).getDouble("total_amount");
                        if (currentTotal == null) currentTotal = 0.0;
                        addProductToSubCollection(orderId, product, quantity, subTotal, currentTotal + subTotal, dialog);
                    } else {
                        createNewProductOrder(product, quantity, subTotal, customerId, dialog);
                    }
                });
    }

    private void createNewProductOrder(Product product, int quantity, double subTotal, String customerId, AlertDialog dialog) {
        String orderId = firestore.collection("order").document().getId();
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("customer_id", customerId);
        orderData.put("order_date", FieldValue.serverTimestamp());
        orderData.put("total_amount", subTotal);
        orderData.put("status", "pending");

        firestore.collection("order").document(orderId).set(orderData)
                .addOnSuccessListener(aVoid -> addProductToSubCollection(orderId, product, quantity, subTotal, -1, dialog));
    }

    private void addProductToSubCollection(String orderId, Product product, int quantity, double subTotal, double newTotal, AlertDialog dialog) {
        Map<String, Object> itemData = new HashMap<>();
        itemData.put("product_id", product.getId());
        itemData.put("quantity", quantity);
        itemData.put("total_price", subTotal);

        firestore.collection("order").document(orderId)
                .collection("buy_product").add(itemData)
                .addOnSuccessListener(ref -> {
                    // Update Stock
                    int newStock = product.getQuantity() - quantity;
                    firestore.collection("products").document(product.getId()).update("quantity", newStock);

                    // Update total if order already existed
                    if (newTotal != -1) {
                        firestore.collection("order").document(orderId).update("total_amount", newTotal);
                    }

                    Toast.makeText(context, "Purchase Successful!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });
    }

    private void deleteProduct(Product product) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete " + product.getName() + "?")
                .setPositiveButton("Yes", (d, w) -> {
                    firestore.collection("products").document(product.getId()).delete()
                            .addOnSuccessListener(u -> Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show());
                }).setNegativeButton("No", null).show();
    }

    private void showEditDialog(Product product) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_product, null);

        EditText etName = view.findViewById(R.id.etProductName);
        EditText etCategory = view.findViewById(R.id.etProductCategory);
        EditText etPrice = view.findViewById(R.id.etProductPrice);
        EditText etQuantity = view.findViewById(R.id.etProductQuantity);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        etName.setText(product.getName());
        etCategory.setText(product.getCategory());
        etPrice.setText(String.valueOf(product.getPrice()));
        etQuantity.setText(String.valueOf(product.getQuantity()));

        AlertDialog dialog = new AlertDialog.Builder(context).setView(view).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnSave.setOnClickListener(v -> {
            try {
                Map<String, Object> updates = new HashMap<>();
                updates.put("name", etName.getText().toString().trim());
                updates.put("category", etCategory.getText().toString().trim());
                updates.put("price", Double.parseDouble(etPrice.getText().toString().trim()));
                updates.put("quantity", Integer.parseInt(etQuantity.getText().toString().trim()));

                firestore.collection("products").document(product.getId())
                        .update(updates)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(context, "Product updated", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        });

            } catch (Exception e) {
                Toast.makeText(context, "Invalid input", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public int getItemCount() { return productList.size(); }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtCategory, txtPrice, txtQuantity, txtStockStatus;
        Button btnEdit, btnDelete;
        TextView txtProductName, txtProductCategory, txtProductPrice, txtProductStock, txtShortName;
        View btnBuy;

        public ProductViewHolder(@NonNull View itemView, boolean isUserView) {
            super(itemView);
            if (isUserView) {
                txtProductName = itemView.findViewById(R.id.txtProductName);
                txtProductCategory = itemView.findViewById(R.id.txtProductCategory);
                txtProductPrice = itemView.findViewById(R.id.txtProductPrice);
                txtProductStock = itemView.findViewById(R.id.txtProductStock);
                txtShortName = itemView.findViewById(R.id.txtShortName);
                btnBuy = itemView.findViewById(R.id.btnBuy);
            } else {
                txtName = itemView.findViewById(R.id.txtName);
                txtCategory = itemView.findViewById(R.id.txtCategory);
                txtPrice = itemView.findViewById(R.id.txtPrice);
                txtQuantity = itemView.findViewById(R.id.txtQuantity);
                txtStockStatus = itemView.findViewById(R.id.txtStockStatus);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}
