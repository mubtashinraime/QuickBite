package com.example.quickbite;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;

public class MenuItem {
    public String id;
    public String name;
    public String description;
    public double price;
    public String imageUrl;
    public boolean available = true;
    public int quantity = 0; // optional if you store available stock
    @ServerTimestamp
    public Timestamp createdAt;

    public MenuItem() {}

    public MenuItem(String name, String description, double price, String imageUrl, boolean available, int quantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.available = available;
        this.quantity = quantity;
    }
}
