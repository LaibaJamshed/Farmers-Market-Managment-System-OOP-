package com.example.frontendoffarmers.customer;

public class CartItem {
    private String productName;
    private double price;
    private int quantity;

    public CartItem(String productName, double price) {
        this.productName = productName;
        this.price = price;
        this.quantity = 1;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void increaseQuantity() {
        quantity++;
    }

    public void decreaseQuantity() {
        if (quantity > 1) {
            quantity--;
        }
    }

    public double getSubtotal() {
        return quantity * price;
    }
}
