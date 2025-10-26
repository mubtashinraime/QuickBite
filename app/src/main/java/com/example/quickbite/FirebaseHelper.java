package com.example.quickbite;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.Transaction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";
    private static FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static FirebaseAuth auth = FirebaseAuth.getInstance();

    public static FirebaseAuth getAuth() {
        return auth;
    }

    public static FirebaseFirestore getDb() {
        return db;
    }

    // Listen for menu items (live) — NOTE: collection name matches your Console ("Menu")
    public static ListenerRegistration listenMenuItems(com.google.firebase.firestore.EventListener<QuerySnapshot> listener) {
        return db.collection("Menu")
                .orderBy("createdAt")
                .addSnapshotListener(listener);
    }

    // Staff: add or update menu item
    public static void addOrUpdateMenuItem(String docId, Map<String, Object> data,
                                           OnSuccessListener<Void> onSuccess,
                                           OnFailureListener onFailure) {
        if (docId == null) {
            db.collection("Menu")
                    .add(data)
                    .addOnSuccessListener(documentReference -> {
                        Log.d(TAG, "Menu item added: " + documentReference.getId());
                        if (onSuccess != null) onSuccess.onSuccess(null);
                    })
                    .addOnFailureListener(e -> { if (onFailure != null) onFailure.onFailure(e); });
        } else {
            db.collection("Menu").document(docId)
                    .set(data, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> { if (onSuccess != null) onSuccess.onSuccess(null); })
                    .addOnFailureListener(e -> { if (onFailure != null) onFailure.onFailure(e); });
        }
    }

    // Place an order: increment counter and write order inside a transaction atomically
    public static void placeOrderWithTransaction(Map<String, Object> orderData,
                                                 OnSuccessListener<DocumentReference> onSuccess,
                                                 OnFailureListener onFailure) {
        final DocumentReference counterRef = db.collection("counters").document("general");
        final DocumentReference orderRef = db.collection("orders").document(); // create new doc ref

        db.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentSnapshot snapshot = transaction.get(counterRef);
            long currentToken = 0;
            if (snapshot.exists() && snapshot.contains("orderToken")) {
                Object v = snapshot.get("orderToken");
                if (v instanceof Long) currentToken = (Long) v;
                else if (v instanceof Integer) currentToken = ((Integer)v).longValue();
            }
            long newToken = currentToken + 1;

            // Update counter
            Map<String, Object> counterUpdates = new HashMap<>();
            counterUpdates.put("orderToken", newToken);
            transaction.set(counterRef, counterUpdates, SetOptions.merge());

            // Prepare order document
            orderData.put("tokenNumber", newToken);
            orderData.put("status", "Placed");
            orderData.put("createdAt", Timestamp.now());
            orderData.put("updatedAt", Timestamp.now());

            // Set the order document inside the transaction
            transaction.set(orderRef, orderData);

            return null;
        }).addOnSuccessListener(aVoid -> {
            // transaction success, return the orderRef
            if (onSuccess != null) onSuccess.onSuccess(orderRef);
        }).addOnFailureListener(e -> {
            if (onFailure != null) onFailure.onFailure(e);
        });
    }

    // Listen for updates on a specific order doc (student)
    public static ListenerRegistration listenOrderStatus(String orderDocId, com.google.firebase.firestore.EventListener<com.google.firebase.firestore.DocumentSnapshot> listener) {
        return db.collection("orders").document(orderDocId).addSnapshotListener(listener);
    }

    // Staff: update order status
    public static void updateOrderStatus(String orderDocId, String newStatus,
                                         OnSuccessListener<Void> onSuccess,
                                         OnFailureListener onFailure) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);
        updates.put("updatedAt", Timestamp.now());
        db.collection("orders").document(orderDocId)
                .update(updates)
                .addOnSuccessListener(aVoid -> { if (onSuccess != null) onSuccess.onSuccess(null); })
                .addOnFailureListener(e -> { if (onFailure != null) onFailure.onFailure(e); });
    }
}