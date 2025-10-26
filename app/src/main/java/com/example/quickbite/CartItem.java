package com.example.quickbite;

import java.io.Serializable;

public class CartItem implements Serializable {
    public String menuId;
    public String name;
    public double price;
    public int qty;

    public CartItem() {}

    public CartItem(String menuId, String name, double price, int qty) {
        this.menuId = menuId;
        this.name = name;
        this.price = price;
        this.qty = qty;
    }

    public double getSubtotal() {
        return price * qty;
    }
}