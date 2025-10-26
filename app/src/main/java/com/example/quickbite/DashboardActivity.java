package com.example.quickbite;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "FB"; // logs will appear under FB tag
    private RecyclerView rvMenu;
    private MenuAdapter adapter;
    private List<MenuItem> menuItems = new ArrayList<>();
    private List<CartItem> cart = new ArrayList<>();
    private ListenerRegistration menuListener;
    private TextView tvGreeting;
    private TextView tvEmpty;
    private FloatingActionButton fabCart;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_dashboard);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "UI failed to load: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        rvMenu = findViewById(R.id.rvMenu);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabCart = findViewById(R.id.fabCart);

        if (FirebaseHelper.getAuth().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        rvMenu.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MenuAdapter(this, menuItems, item -> {
            boolean found = false;
            for (CartItem c : cart) {
                if (c.menuId != null && c.menuId.equals(item.id)) {
                    if (item.quantity > c.qty) {
                        c.qty++;
                        Toast.makeText(this, "Added one more: " + item.name, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "No more stock available", Toast.LENGTH_SHORT).show();
                    }
                    found = true;
                    break;
                }
            }
            if (!found) {
                CartItem ci = new CartItem(item.id, item.name, item.price, 1);
                cart.add(ci);
                Toast.makeText(this, "Added to cart: " + item.name, Toast.LENGTH_SHORT).show();
            }
        });
        rvMenu.setAdapter(adapter);

        fabCart.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, CartActivity.class);
            i.putExtra("cart", new ArrayList<>(cart));
            startActivityForResult(i, 100);
        });

        tvGreeting.setText("Welcome, " + FirebaseHelper.getAuth().getCurrentUser().getEmail());

        // Debug: do a one-time get() to show what Firestore returns and log details
        debugFetchMenuOnce();

        // Start live listener (keeps UI up-to-date)
        startMenuListener();
    }

    private void debugFetchMenuOnce() {
        FirebaseFirestore db = FirebaseHelper.getDb();
        db.collection("Menu")
                .get()
                .addOnSuccessListener((QuerySnapshot snapshots) -> {
                    Log.d(TAG, "debugFetchMenuOnce: success, docCount=" + snapshots.size());
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Log.d(TAG, "docId=" + doc.getId() + " data=" + doc.getData());
                    }
                    runOnUiThread(() -> {
                        if (snapshots.isEmpty()) {
                            tvEmpty.setVisibility(android.view.View.VISIBLE);
                            tvEmpty.setText("No menu items found (Menu collection empty).");
                        } else {
                            tvEmpty.setVisibility(android.view.View.GONE);
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "debugFetchMenuOnce: failed to fetch menu: " + e.getMessage(), e);
                    runOnUiThread(() -> {
                        Toast.makeText(DashboardActivity.this, "Failed to fetch menu: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        tvEmpty.setVisibility(android.view.View.VISIBLE);
                        tvEmpty.setText("Error loading menu. See logs.");
                    });
                });
    }

    private void startMenuListener() {
        try {
            menuListener = FirebaseHelper.getDb().collection("Menu")
                    .orderBy("createdAt", Query.Direction.ASCENDING)
                    .addSnapshotListener((snapshots, error) -> {
                        if (error != null) {
                            Log.e(TAG, "menu listener error: " + error.getMessage(), error);
                            Toast.makeText(DashboardActivity.this, "Error loading menu: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (snapshots != null) {
                            menuItems.clear();
                            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                                try {
                                    MenuItem m = doc.toObject(MenuItem.class);
                                    if (m != null) {
                                        m.id = doc.getId();
                                        if (m.name == null) m.name = "Unnamed";
                                        menuItems.add(m);
                                    }
                                } catch (Exception ex) {
                                    Log.e(TAG, "failed to parse menu doc " + doc.getId() + " : " + ex.getMessage(), ex);
                                }
                            }
                            adapter.notifyDataSetChanged();
                            if (menuItems.isEmpty()) {
                                tvEmpty.setVisibility(android.view.View.VISIBLE);
                                tvEmpty.setText("No items available yet.");
                            } else {
                                tvEmpty.setVisibility(android.view.View.GONE);
                            }
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "startMenuListener: exception: " + e.getMessage(), e);
            Toast.makeText(this, "Failed to start menu listener: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (menuListener != null) menuListener.remove();
        } catch (Exception e) {
            Log.w(TAG, "onDestroy: menuListener remove failed: " + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            ArrayList<CartItem> updated = (ArrayList<CartItem>) data.getSerializableExtra("cart");
            if (updated != null) {
                cart = updated;
            }
        }
    }
}