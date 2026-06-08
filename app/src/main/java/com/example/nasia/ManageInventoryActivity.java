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

public class ManageInventoryActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private PetAdapter adapter;
    private List<Pet> petList;
    private List<Pet> fullPetList;
    private ListenerRegistration listener;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_inventory);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        firestore = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = findViewById(R.id.recyclerInventory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        petList = new ArrayList<>();
        fullPetList = new ArrayList<>();
        adapter = new PetAdapter(this, petList);
        recyclerView.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterPets(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        // Use R.id.btnAdd as defined in activity_manage_inventory.xml
        View btnAdd = findViewById(R.id.btnAdd);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> showAddItemDialog());
        }

        fetchPets();
    }

    private void fetchPets() {
        listener = firestore.collection("pets")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) {
                        Toast.makeText(this, "Failed to load pets", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    fullPetList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Pet pet = doc.toObject(Pet.class);
                        if (pet != null) {
                            pet.setId(doc.getId());
                            fullPetList.add(pet);
                        }
                    }
                    filterPets(etSearch.getText().toString());
                });
    }

    private void filterPets(String query) {
        petList.clear();
        String lowerQuery = query.toLowerCase().trim();
        for (Pet p : fullPetList) {
            String name = p.getName() != null ? p.getName().toLowerCase() : "";
            String category = p.getCategory() != null ? p.getCategory().toLowerCase() : "";
            if (lowerQuery.isEmpty() || name.contains(lowerQuery) || category.contains(lowerQuery)) {
                petList.add(p);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showAddItemDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null);

        EditText etName = view.findViewById(R.id.etPetName);
        EditText etCategory = view.findViewById(R.id.etPetCategory);
        EditText etPrice = view.findViewById(R.id.etPetPrice);
        EditText etRentPrice = view.findViewById(R.id.etPetRentPrice);
        EditText etStatus = view.findViewById(R.id.etPetStatus);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnSave.setOnClickListener(v -> {
            try {
                String id = firestore.collection("pets").document().getId();
                Pet pet = new Pet(
                        id,
                        etName.getText().toString().trim(),
                        etCategory.getText().toString().trim(),
                        Double.parseDouble(etPrice.getText().toString().trim()),
                        Double.parseDouble(etRentPrice.getText().toString().trim()),
                        etStatus.getText().toString().trim()
                );

                firestore.collection("pets")
                        .document(id)
                        .set(pet)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Pet added", Toast.LENGTH_SHORT).show();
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
