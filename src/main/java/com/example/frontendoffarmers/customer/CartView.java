package com.example.frontendoffarmers.customer;

import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.io.*;
import java.time.Instant;
import java.util.*;

public class CartView {
    public void show(BorderPane root) {
        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(25));
        contentBox.setStyle("-fx-background-color: #f8fff8;");
        Label cartTitle = StyleUtils.createTitleLabel("My Cart");

        VBox itemsBox = new VBox(15);
        itemsBox.setPadding(new Insets(10));
        itemsBox.setAlignment(Pos.TOP_LEFT);

        List<CartItem> cartItems = Cart.getCartItems();

        if (cartItems.isEmpty()) {
            Label emptyLabel = new Label("Your cart is empty.");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #5a7d5a;");
            itemsBox.getChildren().add(emptyLabel);
        } else {
            for (CartItem item : cartItems) {
                itemsBox.getChildren().add(createCartItemRow(item, root));
            }
            // Total Price & Checkout Button
            double total = Cart.getTotalPrice();
            HBox totalBox = new HBox();
            totalBox.setAlignment(Pos.CENTER_RIGHT);
            totalBox.setPadding(new Insets(20, 10, 20, 0));
            Label totalLabel = new Label("Total: $" + String.format("%.2f", total));
            totalLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");
            totalBox.getChildren().add(totalLabel);

            Button checkoutButton = StyleUtils.createStyledButton("Proceed to Checkout", true);
            checkoutButton.setOnAction(e -> handleCheckout(root));

            VBox checkoutBox = new VBox(20, totalBox, checkoutButton);
            checkoutBox.setAlignment(Pos.CENTER);
            checkoutBox.setPadding(new Insets(20));
            itemsBox.getChildren().add(checkoutBox);
        }

        contentBox.getChildren().addAll(cartTitle, itemsBox);
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");
        root.setCenter(scrollPane);
    }

    private HBox createCartItemRow(CartItem item, BorderPane root) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-padding: 10;");

        Label nameLabel = new Label(item.getProductName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");
        nameLabel.setMinWidth(200);

        Label priceLabel = new Label(String.format("$%.2f", item.getPrice()));
        priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a7d5a;");

        HBox quantityBox = new HBox(5);
        quantityBox.setAlignment(Pos.CENTER);
        Button decreaseBtn = StyleUtils.createStyledButton("-", false);
        decreaseBtn.setOnAction(e -> {
            item.decreaseQuantity();
            notifyAndRefresh(root);
        });

        Label quantityLabel = new Label(String.valueOf(item.getQuantity()));
        quantityLabel.setStyle("-fx-font-size: 14px; -fx-min-width: 30; -fx-alignment: center;");
        Button increaseBtn = StyleUtils.createStyledButton("+", false);
        increaseBtn.setOnAction(e -> {
            item.increaseQuantity();
            notifyAndRefresh(root);
        });
        quantityBox.getChildren().addAll(decreaseBtn, quantityLabel, increaseBtn);

        Label subtotalLabel = new Label("$" + String.format("%.2f", item.getSubtotal()));
        subtotalLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Button removeBtn = StyleUtils.createStyledButton("Remove", false);
        removeBtn.setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828;");
        removeBtn.setOnAction(e -> {
            Cart.removeFromCart(item.getProductName());
            notifyAndRefresh(root);
        });

        row.getChildren().addAll(nameLabel, priceLabel, quantityBox, subtotalLabel, removeBtn);
        return row;
    }

    private void handleCheckout(BorderPane root) {
        String customerId = CustomerSession.getLoggedInCustomer();
        if (customerId == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "You must be logged in to place an order.");
            StyleUtils.setupAlert(alert);
            alert.showAndWait();
            return;
        }

        // Check if account is blocked
        if (isAccountBlocked()) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Your account is currently blocked. Please contact support.");
            StyleUtils.setupAlert(alert);
            alert.showAndWait();
            return;
        }

        // 1. First update the inventory quantities
        try {
            updateInventoryQuantities();
        } catch (IOException e) {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR, "Could not update inventory. Please try again.");
            StyleUtils.setupAlert(errorAlert);
            errorAlert.showAndWait();
            return;
        }

        // 2. Generate new order details
        String orderId = String.valueOf(System.currentTimeMillis());
        String orderDate = Instant.now().toString();
        String paymentStatus = "Paid";
        String status = "Pending";
        String customerName = CustomerSession.getLoggedInCustomerName();
        String total = String.format("%.2f", Cart.getTotalPrice());

        StringBuilder items = new StringBuilder();
        for (CartItem item : Cart.getCartItems()) {
            items.append(item.getProductName())
                    .append("*").append(item.getQuantity())
                    .append("*").append(item.getPrice()).append(";");
        }

        String orderLine = String.join("::",
                orderId,
                customerId,
                orderDate,
                total,
                paymentStatus,
                status,
                items.toString(),
                customerName
        );

        // 3. Write to orders file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("orders.txt", true))) {
            writer.write(orderLine);
            writer.newLine();
        } catch (IOException ex) {
            ex.printStackTrace();
            Alert errorAlert = new Alert(Alert.AlertType.ERROR, "Could not save your order. Please try again.");
            StyleUtils.setupAlert(errorAlert);
            errorAlert.showAndWait();
            return;
        }

        // 4. Show confirmation and clear cart
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Checkout");
        alert.setHeaderText("Order Placed Successfully!");
        alert.setContentText("Thank you for your purchase! Your Order ID is " + orderId);
        StyleUtils.setupAlert(alert);
        alert.showAndWait();

        Cart.clearCart();
        show(root); // Refresh the cart view
    }

    private boolean isAccountBlocked() {
        String currentEmail = CustomerSession.getLoggedInCustomerEmail();
        try {
            List<String> customerLines = readAllCustomers();
            for (String line : customerLines) {
                String[] parts = line.split("::");
                if (parts.length >= 5 && parts[3].equals(currentEmail)) {
                    // Check the status field (last field or second last if address exists)
                    String status = parts[parts.length - 1];
                    return "Blocked".equalsIgnoreCase(status);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    private List<String> readAllCustomers() throws IOException {
        List<String> customerLines = new ArrayList<>();
        File file = new File("customers.txt");

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.trim().isEmpty()) {
                        customerLines.add(line);
                    }
                }
            }
        }
        return customerLines;
    }

    private void updateInventoryQuantities() throws IOException {
        // Read all items from file
        File itemsFile = new File("data/items.txt");
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(itemsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        // Update quantities for items in cart
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("::");
            if (parts.length == 5) {
                String itemName = parts[1];
                for (CartItem cartItem : Cart.getCartItems()) {
                    if (cartItem.getProductName().equals(itemName)) {
                        int currentQty = Integer.parseInt(parts[3]);
                        int newQty = currentQty - cartItem.getQuantity();
                        if (newQty < 0) {
                            throw new IOException("Not enough stock for " + itemName);
                        }
                        parts[3] = String.valueOf(newQty);
                        lines.set(i, String.join("::", parts));
                        break;
                    }
                }
            }
        }

        // Write updated items back to file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(itemsFile))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private void notifyAndRefresh(BorderPane root) {
        if (Cart.getTotalItemCount() == 0) {
            Cart.clearCart();
        }
        show(root); // Re-render the cart view
    }
}