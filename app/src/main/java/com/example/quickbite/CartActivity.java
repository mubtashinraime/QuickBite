package com.example.quickbite;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private TextView tvTotal;
    private Button btnPlaceOrder;
    private ArrayList<CartItem> cart;
    private CartAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        rvCart = findViewById(R.id.rvCart);
        tvTotal = findViewById(R.id.tvTotal);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        cart = (ArrayList<CartItem>) getIntent().getSerializableExtra("cart");
        if (cart == null) cart = new ArrayList<>();
        adapter = new CartAdapter(this, cart, (position, newQty) -> {
            // recalc total when quantity changes or item removed
            recalcTotal();
        });
        rvCart.setAdapter(adapter);
        recalcTotal();

        btnPlaceOrder.setOnClickListener(v -> {
            if (cart.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            placeOrder();
        });
    }

    private void recalcTotal() {
        double total = 0;
        for (CartItem c : cart) total += c.getSubtotal();
        // Total in Taka
        tvTotal.setText(String.format("Total: ৳ %.2f", total));
    }

    private void placeOrder() {
        // Build order data map
        Map<String, Object> orderData = new HashMap<>();
        String uid = FirebaseHelper.getAuth().getCurrentUser().getUid();
        orderData.put("userId", uid);
        // items: list of maps
        List<Map<String, Object>> items = new ArrayList<>();
        double total = 0;
        for (CartItem c : cart) {
            Map<String, Object> m = new HashMap<>();
            m.put("menuId", c.menuId);
            m.put("name", c.name);
            m.put("price", c.price);
            m.put("qty", c.qty);
            items.add(m);
            total += c.getSubtotal();
        }
        orderData.put("items", items);
        orderData.put("total", total);

        // disable button to prevent double taps
        btnPlaceOrder.setEnabled(false);

        FirebaseHelper.placeOrderWithTransaction(orderData, new OnSuccessListener<DocumentReference>() {
            @Override
            public void onSuccess(DocumentReference docRef) {
                // Show token from the written document: fetch it
                docRef.get().addOnSuccessListener(snapshot -> {
                    Long token = snapshot.getLong("tokenNumber");
                    String orderId = docRef.getId();
                    new AlertDialog.Builder(CartActivity.this)
                            .setTitle("Order Placed")
                            .setMessage("Order ID: " + orderId + "\nToken: " + (token != null ? token : "N/A"))
                            .setPositiveButton("OK", (dialog, which) -> {
                                // clear cart and return to dashboard with updated cart
                                cart.clear();
                                Intent i = new Intent();
                                i.putExtra("cart", cart);
                                setResult(RESULT_OK, i);
                                finish();
                            })
                            .show();
                }).addOnFailureListener(e -> {
                    Toast.makeText(CartActivity.this, "Order placed but failed to fetch token: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnPlaceOrder.setEnabled(true);
                });
            }
        }, new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                btnPlaceOrder.setEnabled(true);
                Toast.makeText(CartActivity.this, "Failed to place order: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}