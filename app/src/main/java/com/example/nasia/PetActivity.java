package com.example.nasia;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.List;

public class PetActivity extends AppCompatActivity {

    private RecyclerView rvUserPets;
    private PetAdapter adapter;
    private List<Pet> petList;
    private List<Pet> fullPetList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private EditText etSearch;
    private ListenerRegistration listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvUserPets = findViewById(R.id.rvUserPets);
        rvUserPets.setLayoutManager(new LinearLayoutManager(this));
        
        petList = new ArrayList<>();
        fullPetList = new ArrayList<>();
        adapter = new PetAdapter(this, petList, true); 
        rvUserPets.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearchPet);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterPets(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnPetLogout).setOnClickListener(v -> showLogoutDialog());

        loadPets();
        setupBottomNavigation();
    }

    private void loadPets() {
        listener = db.collection("pets").addSnapshotListener((value, error) -> {
            if (error != null || value == null) return;
            fullPetList.clear();
            for (DocumentSnapshot doc : value.getDocuments()) {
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
            if (lowerQuery.isEmpty() || p.getName().toLowerCase().contains(lowerQuery) || 
                p.getCategory().toLowerCase().contains(lowerQuery)) {
                petList.add(p);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure for logging out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mAuth.signOut();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.navHome).setOnClickListener(v -> startActivity(new Intent(this, UserDashboardActivity.class)));
        findViewById(R.id.navShop).setOnClickListener(v -> startActivity(new Intent(this, ShopActivity.class)));
        findViewById(R.id.navPet).setOnClickListener(v -> {});
        findViewById(R.id.navHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.navSetting).setOnClickListener(v -> startActivity(new Intent(this, SettingActivity.class)));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) listener.remove();
    }
}
