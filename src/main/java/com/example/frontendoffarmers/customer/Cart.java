package com.example.frontendoffarmers.customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private static final Map<String, CartItem> cartItems = new HashMap<>();
    private static Runnable updateCallback;

    public static void addToCart(String productName, double price) {
        if (cartItems.containsKey(productName)) {
            cartItems.get(productName).increaseQuantity();
        } else {
            cartItems.put(productName, new CartItem(productName, price));
        }
        triggerUpdate();
    }

    public static void removeFromCart(String productName) {
        cartItems.remove(productName);
        triggerUpdate();
    }

    public static List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems.values());
    }

    public static int getTotalItemCount() {
        return cartItems.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public static double getTotalPrice() {
        return cartItems.values().stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public static void clearCart() {
        cartItems.clear();
        triggerUpdate();
    }

    public static void setCartUpdateCallback(Runnable callback) {
        updateCallback = callback;
    }

    public static void triggerUpdate() {
        if (updateCallback != null) {
            updateCallback.run();
        }
    }
}
