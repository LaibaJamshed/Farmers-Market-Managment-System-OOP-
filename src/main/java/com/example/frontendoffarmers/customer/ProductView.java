package com.example.frontendoffarmers.customer;

import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.io.*;
import java.util.*;

public class ProductView {
    private Map<String, Integer> currentStock = new HashMap<>();

    public void show(BorderPane root, String categoryName) {
        // Load current stock levels
        loadCurrentStock();

        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(25));
        contentBox.setStyle("-fx-background-color: #f8fff8;");

        Label categoryLabel = StyleUtils.createTitleLabel(categoryName);

        List<Item> filteredItems = loadItemsForCategory(categoryName);
        if (filteredItems.isEmpty()) {
            Label emptyLabel = new Label("No products available in this category.");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #5a7d5a;");
            contentBox.getChildren().add(emptyLabel);
        } else {
            for (Item item : filteredItems) {
                // Update item quantity with current stock
                item.setQuantity(currentStock.getOrDefault(item.getName(), item.getQuantity()));
                contentBox.getChildren().add(createProductCard(item, root));
            }
        }

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");
        root.setCenter(scrollPane);
    }

    private void loadCurrentStock() {
        currentStock.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader("data/items.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("::");
                if (parts.length == 5) {
                    currentStock.put(parts[1], Integer.parseInt(parts[3]));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<Item> loadItemsForCategory(String categoryName) {
        List<Item> items = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("data/items.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("::");
                if (parts.length == 5 && parts[0].equalsIgnoreCase(categoryName)) {
                    Item.Category cat = Item.Category.fromString(parts[0]);
                    String name = parts[1];
                    double price = Double.parseDouble(parts[2]);
                    int quantity = Integer.parseInt(parts[3]);
                    String imagePath = parts[4];

                    items.add(new Item(cat, name, price, quantity, imagePath));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return items;
    }

    private HBox createProductCard(Item item, BorderPane root) {
        HBox card = new HBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");
        card.setPrefWidth(800);

        // Product Image
        try {
            ImageView imageView = new ImageView(new Image(new FileInputStream(item.getImagePath())));
            imageView.setFitWidth(120);
            imageView.setFitHeight(120);
            imageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);");
            card.getChildren().add(imageView);
        } catch (Exception e) {
            Label imagePlaceholder = new Label("[Image]");
            imagePlaceholder.setMinSize(120, 120);
            imagePlaceholder.setStyle("-fx-border-color: #e0e0e0; -fx-alignment: center;");
            card.getChildren().add(imagePlaceholder);
        }

        // Product Details
        VBox detailsBox = new VBox(8);
        detailsBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Label priceLabel = new Label("$" + item.getPrice() + " per unit");
        priceLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #4CAF50;");

        Label stockLabel = new Label("In Stock: " + item.getQuantity());
        stockLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " +
                (item.getQuantity() > 0 ? "#5a7d5a" : "#c62828"));

        detailsBox.getChildren().addAll(nameLabel, priceLabel, stockLabel);

        // Add to Cart Button
        Button addToCartBtn = StyleUtils.createStyledButton("Add to Cart", true);
        addToCartBtn.setDisable(item.getQuantity() <= 0);
        addToCartBtn.setOnAction(e -> {
            Cart.addToCart(item.getName(), item.getPrice());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Cart");
            alert.setHeaderText(null);
            alert.setContentText(item.getName() + " added to cart!");
            StyleUtils.setupAlert(alert);
            alert.showAndWait();
            show(root, item.getCategory().getDisplayName()); // Refresh the product view
        });

        card.getChildren().addAll(detailsBox, addToCartBtn);
        return card;
    }
}