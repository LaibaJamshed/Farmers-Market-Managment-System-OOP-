package com.example.frontendoffarmers.customer;

public class Item {

    public enum Category {
        FRUITS_VEGETABLES("Fruits & Vegetables"),
        DAIRY_PRODUCTS("Dairy Products"),
        CANNED_GOODS("Canned Goods"),
        SPICES("Spices"),
        FROZEN_ITEMS("Frozen Items");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }

        public static Category fromString(String text) {
            text = text.trim();
            for (Category c : Category.values()) {
                if (c.displayName.equalsIgnoreCase(text)) {
                    return c;
                }
            }
            throw new IllegalArgumentException("Invalid category: " + text);
        }
    }

    private Category category;
    private String name;
    private double price;
    private int quantity;
    private String imagePath;

    public Item(Category category, String name, double price, int quantity, String imagePath) {
        this.category = category;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imagePath = imagePath;
    }

    public Category getCategory() { return category; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImagePath() { return imagePath; }

    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setImagePath(String path) { this.imagePath = path; }
}
