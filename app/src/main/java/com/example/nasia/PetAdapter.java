package com.example.nasia;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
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
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

    private List<Pet> petList;
    private Context context;
    private FirebaseFirestore firestore;
    private boolean isUserView;

    public PetAdapter(Context context, List<Pet> petList) {
        this(context, petList, false);
    }

    public PetAdapter(Context context, List<Pet> petList, boolean isUserView) {
        this.context = context;
        this.petList = petList;
        this.firestore = FirebaseFirestore.getInstance();
        this.isUserView = isUserView;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = isUserView ? R.layout.item_pet_card : R.layout.item_inventory_card;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new PetViewHolder(view, isUserView);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        Pet pet = petList.get(position);

        if (isUserView) {
            holder.txtPetName.setText(pet.getName());
            holder.txtPetCategory.setText("Category: " + pet.getCategory());
            holder.txtPetPrice.setText("Buy: RM " + String.format("%.2f", pet.getPrice()));

            if (holder.txtPetRentPrice != null) {
                holder.txtPetRentPrice.setText("Rent: RM " + String.format("%.2f", pet.getRentPrice()) + " /day");
            }

            holder.txtPetIconLabel.setText(pet.getName().substring(0, Math.min(pet.getName().length(), 3)));

            if (holder.txtPetStatus != null) {
                holder.txtPetStatus.setText("Status: " + pet.getStatus());
            }

            holder.btnPetAction.setOnClickListener(v -> {
                if (isAvailable(pet)) {
                    showBuyDialog(pet);
                } else {
                    showNotAvailableToast("buy");
                }
            });

            if (holder.btnPetRent != null) {
                holder.btnPetRent.setOnClickListener(v -> {
                    if (!isSold(pet)) {
                        showRentDialog(pet);
                    } else {
                        showNotAvailableToast("rent");
                    }
                });
            }
        } else {
            holder.txtName.setText(pet.getName());
            holder.txtCategory.setText("Category: " + pet.getCategory());
            holder.txtPrice.setText("Buy: RM " + String.format("%.2f", pet.getPrice()));

            if (holder.txtRentPrice != null) {
                holder.txtRentPrice.setText("Rent: RM " + String.format("%.2f", pet.getRentPrice()) + " /day");
            }

            holder.txtStatusDisplay.setText(pet.getStatus());

            holder.btnDelete.setOnClickListener(v -> deletePet(pet));
            holder.btnEdit.setOnClickListener(v -> showEditDialog(pet));
        }
    }

    private boolean isAvailable(Pet pet) {
        return pet.getStatus() != null && pet.getStatus().equalsIgnoreCase("available");
    }

    private boolean isSold(Pet pet) {
        return pet.getStatus() != null && pet.getStatus().equalsIgnoreCase("sold");
    }

    private void showNotAvailableToast(String action) {
        Toast.makeText(context, "This pet is already " + action + " or unavailable.", Toast.LENGTH_SHORT).show();
    }

    private void showBuyDialog(Pet pet) {
        new AlertDialog.Builder(context)
                .setTitle("Add to Order")
                .setMessage("Add " + pet.getName() + " to your cart for RM " + String.format("%.2f", pet.getPrice()) + "?")
                .setPositiveButton("Add to Order", (d, w) -> createOrUpdateOrder(pet, "buy_pet", null, null))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRentDialog(Pet pet) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_voucher, null);
        
        // Update the title of the dialog
        TextView tvTitle = view.findViewById(R.id.txtDialogTitle);
        if (tvTitle != null) tvTitle.setText("Add Rent Date");

        EditText etStart = view.findViewById(R.id.etVoucherCode);
        EditText etEnd = view.findViewById(R.id.etVoucherName);
        EditText etDiscount = view.findViewById(R.id.etDiscountAmount);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        if (etDiscount != null) etDiscount.setVisibility(View.GONE);

        etStart.setHint("Rent Start Date");
        etStart.setFocusable(false);
        etEnd.setHint("Rent End Date");
        etEnd.setFocusable(false);
        btnSave.setText("ADD TO ORDER");

        final Calendar calStart = Calendar.getInstance();
        final Calendar calEnd = Calendar.getInstance();

        etStart.setOnClickListener(v -> showDatePicker(etStart, calStart, true));
        etEnd.setOnClickListener(v -> showDatePicker(etEnd, calEnd, false));

        AlertDialog dialog = new AlertDialog.Builder(context).setView(view).create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnSave.setOnClickListener(v -> {
            if (etStart.getText().toString().isEmpty() || etEnd.getText().toString().isEmpty()) {
                Toast.makeText(context, "Select dates", Toast.LENGTH_SHORT).show();
                return;
            }
            if (calEnd.before(calStart)) {
                Toast.makeText(context, "End date cannot be before start date", Toast.LENGTH_SHORT).show();
                return;
            }

            // Perform clash check across all existing rentals
            checkBookingConflict(pet.getId(), calStart.getTime(), calEnd.getTime(), () -> {
                createOrUpdateOrder(pet, "rent_pet", calStart.getTime(), calEnd.getTime());
                dialog.dismiss();
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void checkBookingConflict(String petId, Date start, Date end, Runnable onNoConflict) {
        firestore.collectionGroup("rent_pet")
                .whereEqualTo("pet_id", petId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean conflict = false;
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Date exStart = doc.getDate("rent_start_date");
                        Date exEnd = doc.getDate("rent_end_date");

                        if (exStart != null && exEnd != null) {
                            if (start.compareTo(exEnd) <= 0 && end.compareTo(exStart) >= 0) {
                                conflict = true;
                                break;
                            }
                        }
                    }

                    if (conflict) {
                        Toast.makeText(context, "Conflict! This pet is already booked for the selected dates.", Toast.LENGTH_LONG).show();
                    } else {
                        onNoConflict.run();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Error checking availability: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showDatePicker(EditText et, Calendar cal, boolean isStart) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(context, (view, year, month, day) -> {
            cal.set(year, month, day);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            et.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime()));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private double calculateRentTotal(double dailyPrice, Date start, Date end) {
        if (start == null || end == null) return dailyPrice;
        long diff = end.getTime() - start.getTime();
        long days = (diff / (1000 * 60 * 60 * 24)) + 1; 
        if (days < 1) days = 1;
        return dailyPrice * days;
    }

    private void createOrUpdateOrder(Pet pet, String type, Date startDate, Date endDate) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        double subTotal = "rent_pet".equals(type) ? calculateRentTotal(pet.getRentPrice(), startDate, endDate) : pet.getPrice();

        firestore.collection("order")
                .whereEqualTo("customer_id", uid)
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String orderId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        Double currentTotal = queryDocumentSnapshots.getDocuments().get(0).getDouble("total_amount");
                        if (currentTotal == null) currentTotal = 0.0;
                        updateOrderWithSubCollection(orderId, pet, type, startDate, endDate, subTotal, currentTotal + subTotal);
                    } else {
                        createNewOrder(pet, type, startDate, endDate, subTotal, uid);
                    }
                });
    }

    private void createNewOrder(Pet pet, String type, Date startDate, Date endDate, double subTotal, String customerId) {
        String orderId = firestore.collection("order").document().getId();
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("customer_id", customerId);
        orderData.put("order_date", FieldValue.serverTimestamp());
        orderData.put("total_amount", subTotal);
        orderData.put("status", "pending");

        firestore.collection("order").document(orderId).set(orderData)
                .addOnSuccessListener(aVoid -> updateOrderWithSubCollection(orderId, pet, type, startDate, endDate, subTotal, -1));
    }

    private void updateOrderWithSubCollection(String orderId, Pet pet, String type, Date startDate, Date endDate, double subTotal, double newTotal) {
        Map<String, Object> subData = new HashMap<>();
        subData.put("pet_id", pet.getId());
        subData.put("total_price", subTotal);

        if ("rent_pet".equals(type)) {
            subData.put("rent_start_date", startDate);
            subData.put("rent_end_date", endDate);
        }

        firestore.collection("order").document(orderId)
                .collection(type).add(subData)
                .addOnSuccessListener(documentReference -> {
                    if (newTotal != -1) {
                        firestore.collection("order").document(orderId).update("total_amount", newTotal);
                    }
                    if (pet.getStatus().equalsIgnoreCase("available")) {
                        String newStatus = "buy_pet".equals(type) ? "sold" : "rented";
                        firestore.collection("pets").document(pet.getId()).update("status", newStatus);
                    }
                    Toast.makeText(context, "Added to order successfully!", Toast.LENGTH_SHORT).show();
                });
    }

    private void deletePet(Pet pet) {
        new AlertDialog.Builder(context).setTitle("Delete").setMessage("Are you sure? This will remove the pet permanently from inventory.")
                .setPositiveButton("Yes", (d, w) -> {
                    firestore.collection("pets").document(pet.getId()).delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(context, "Pet deleted from database", Toast.LENGTH_SHORT).show();
                            });
                }).setNegativeButton("No", null).show();
    }

    private void showEditDialog(Pet pet) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_item, null);

        EditText etName = view.findViewById(R.id.etPetName);
        EditText etCategory = view.findViewById(R.id.etPetCategory);
        EditText etPrice = view.findViewById(R.id.etPetPrice);
        EditText etRentPrice = view.findViewById(R.id.etPetRentPrice);
        EditText etStatus = view.findViewById(R.id.etPetStatus);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        etName.setText(pet.getName());
        etCategory.setText(pet.getCategory());
        etPrice.setText(String.valueOf(pet.getPrice()));
        etRentPrice.setText(String.valueOf(pet.getRentPrice()));
        etStatus.setText(pet.getStatus());

        AlertDialog dialog = new AlertDialog.Builder(context).setView(view).create();
        btnSave.setText("UPDATE PET");

        btnSave.setOnClickListener(v -> {
            try {
                Map<String, Object> updates = new HashMap<>();
                updates.put("name", etName.getText().toString().trim());
                updates.put("category", etCategory.getText().toString().trim());
                updates.put("price", Double.parseDouble(etPrice.getText().toString().trim()));
                updates.put("rentPrice", Double.parseDouble(etRentPrice.getText().toString().trim()));
                updates.put("status", etStatus.getText().toString().trim());

                firestore.collection("pets")
                        .document(pet.getId())
                        .update(updates)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(context, "Pet updated", Toast.LENGTH_SHORT).show();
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
    public int getItemCount() { return petList.size(); }

    static class PetViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtCategory, txtPrice, txtRentPrice, txtStatusDisplay;
        Button btnEdit, btnDelete;
        TextView txtPetName, txtPetCategory, txtPetPrice, txtPetRentPrice, txtPetIconLabel, txtPetActionLabel, txtPetStatus;
        View btnPetAction, btnPetRent;

        public PetViewHolder(@NonNull View itemView, boolean isUserView) {
            super(itemView);
            if (isUserView) {
                txtPetName = itemView.findViewById(R.id.txtPetName);
                txtPetCategory = itemView.findViewById(R.id.txtPetCategory);
                txtPetPrice = itemView.findViewById(R.id.txtPetPrice);
                txtPetRentPrice = itemView.findViewById(R.id.txtPetRentPrice);
                txtPetIconLabel = itemView.findViewById(R.id.txtPetIconLabel);
                txtPetActionLabel = itemView.findViewById(R.id.txtPetActionLabel);
                txtPetStatus = itemView.findViewById(R.id.txtPetStatus);
                btnPetAction = itemView.findViewById(R.id.btnPetAction);
                btnPetRent = itemView.findViewById(R.id.btnPetRent);
            } else {
                txtName = itemView.findViewById(R.id.txtName);
                txtCategory = itemView.findViewById(R.id.txtCategory);
                txtPrice = itemView.findViewById(R.id.txtPrice);
                txtRentPrice = itemView.findViewById(R.id.txtRentPrice);
                txtStatusDisplay = itemView.findViewById(R.id.txtStatusDisplay);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}
