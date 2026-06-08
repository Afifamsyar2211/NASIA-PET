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

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private UserAdapter adapter;
    private List<User> userList;
    private List<User> fullUserList;
    private ListenerRegistration listener;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        firestore = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = findViewById(R.id.recyclerUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        fullUserList = new ArrayList<>();
        
        adapter = new UserAdapter(this, userList, 
                this::showUserDialog, 
                this::showDeleteConfirmation);
        
        recyclerView.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterUsers(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddUser).setOnClickListener(v -> showUserDialog(null));

        fetchUsersRealtime();
    }

    private void fetchUsersRealtime() {
        listener = firestore.collection("users")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshots != null) {
                        fullUserList.clear();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            User user = doc.toObject(User.class);
                            if (user != null) {
                                user.setId(doc.getId()); // Set document ID manually
                                fullUserList.add(user);
                            }
                        }
                        filterUsers(etSearch.getText().toString());
                    }
                });
    }

    private void showUserDialog(User existingUser) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.etUserName);
        EditText etEmail = view.findViewById(R.id.etUserEmail);
        EditText etStatus = view.findViewById(R.id.etUserStatus);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        if (existingUser != null) {
            etName.setText(existingUser.getName());
            etEmail.setText(existingUser.getEmail());
            etStatus.setText(existingUser.getStatus());
            btnSave.setText("UPDATE USER");
            btnSave.setEnabled(true);
            btnSave.setAlpha(1.0f);
        } else {
            btnSave.setText("SAVE USER");
            btnSave.setEnabled(false);
            btnSave.setAlpha(0.5f);
        }

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean ready = !etName.getText().toString().trim().isEmpty() &&
                                !etEmail.getText().toString().trim().isEmpty() &&
                                !etStatus.getText().toString().trim().isEmpty();
                btnSave.setEnabled(ready);
                btnSave.setAlpha(ready ? 1.0f : 0.5f);
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        etName.addTextChangedListener(watcher);
        etEmail.addTextChangedListener(watcher);
        etStatus.addTextChangedListener(watcher);

        btnSave.setOnClickListener(v -> {
            String id = existingUser != null ? existingUser.getId() : firestore.collection("users").document().getId();
            User user = new User(id, 
                etName.getText().toString().trim(), 
                etEmail.getText().toString().trim(), 
                etStatus.getText().toString().trim());

            firestore.collection("users").document(id).set(user)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, existingUser != null ? "User updated" : "User added", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showDeleteConfirmation(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete " + user.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    firestore.collection("users").document(user.getId()).delete()
                            .addOnSuccessListener(unused -> Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void filterUsers(String query) {
        userList.clear();
        String lowerQuery = query.toLowerCase().trim();
        for (User u : fullUserList) {
            String name = u.getName() != null ? u.getName().toLowerCase() : "";
            String email = u.getEmail() != null ? u.getEmail().toLowerCase() : "";
            if (lowerQuery.isEmpty() || name.contains(lowerQuery) || email.contains(lowerQuery)) {
                userList.add(u);
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) listener.remove();
    }
}
