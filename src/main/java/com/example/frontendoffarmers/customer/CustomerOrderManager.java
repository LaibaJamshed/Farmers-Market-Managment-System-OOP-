package com.example.frontendoffarmers.customer;

import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

public class CustomerOrderManager {
    public void show(BorderPane root) {
        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(25));
        contentBox.setStyle("-fx-background-color: #f8fff8;");

        Label ordersTitle = StyleUtils.createTitleLabel("My Orders");

        String customerId = CustomerSession.getLoggedInCustomer();
        if (customerId == null) {
            Label loginLabel = new Label("Please log in to view your orders.");
            loginLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #5a7d5a;");
            contentBox.getChildren().add(loginLabel);
        } else {
            List<String> myOrders = loadCustomerOrders(customerId);

            if (myOrders.isEmpty()) {
                Label emptyLabel = new Label("No orders found.");
                emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #5a7d5a;");
                contentBox.getChildren().add(emptyLabel);
            } else {
                for (String order : myOrders) {
                    contentBox.getChildren().add(createOrderCard(order));
                }
            }
        }

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");
        root.setCenter(scrollPane);
    }

    private List<String> loadCustomerOrders(String customerId) {
        List<String> orders = new ArrayList<>();
        File orderFile = new File("orders.txt");
        if (!orderFile.exists()) return orders;

        try (BufferedReader reader = new BufferedReader(new FileReader(orderFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // Check both old and new format for customer ID
                String[] parts = line.split("::");
                if ((parts.length >= 8 && parts[1].equals(customerId)) || // New format
                        (parts.length >= 1 && parts[0].equals(customerId))) {  // Old format
                    orders.add(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return orders;
    }

    private VBox createOrderCard(String orderLine) {
        String[] parts = orderLine.split("::");
        VBox orderBox = new VBox(10);
        orderBox.setPadding(new Insets(15));
        orderBox.setSpacing(8);
        orderBox.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        // Order header with ID and date
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        String orderId, orderDate;

        // New format
        if (parts.length >= 8) {
            orderId = parts[0];
            orderDate = formatDate(parts[2]);
        }
        // Old format
        else if (parts.length >= 5) {
            orderId = parts[4];
            orderDate = parts.length > 5 ? parts[5] : "N/A";
        } else {
            orderId = "N/A";
            orderDate = "N/A";
        }

        Label orderIdLabel = new Label("Order #" + orderId);
        orderIdLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Label dateLabel = new Label("Placed: " + orderDate);
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a7d5a;");

        headerBox.getChildren().addAll(orderIdLabel, dateLabel);

        // Order items
        VBox itemsBox = new VBox(5);
        itemsBox.setPadding(new Insets(10, 0, 10, 0));

        Label itemsTitle = new Label("Order Items:");
        itemsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #5a7d5a;");
        itemsBox.getChildren().add(itemsTitle);

        String itemsString = parts.length >= 8 ? parts[6] : parts[1];
        String[] items = itemsString.split(";");
        for (String item : items) {
            if (!item.isEmpty()) {
                String[] itemParts = item.split("\\*");
                if (itemParts.length == 3) {
                    Label itemLabel = new Label(
                            String.format("• %s × %s ($%s each)",
                                    itemParts[0], itemParts[1], itemParts[2]));
                    itemLabel.setStyle("-fx-font-size: 14px;");
                    itemsBox.getChildren().add(itemLabel);
                }
            }
        }

        // Order summary
        HBox summaryBox = new HBox(20);
        summaryBox.setAlignment(Pos.CENTER_LEFT);

        String total = parts.length >= 8 ? parts[3] : parts[2];
        Label totalLabel = new Label("Total: $" + total);
        totalLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e5339;");

        String status = parts.length >= 8 ? parts[5] : parts[3];
        Label statusLabel = new Label("Status: " + status);
        statusLabel.setStyle(getStatusStyle(status));

        summaryBox.getChildren().addAll(totalLabel, statusLabel);

        orderBox.getChildren().addAll(headerBox, itemsBox, new Separator(), summaryBox);
        return orderBox;
    }

    private String formatDate(String dateString) {
        try {
            // Try parsing ISO format (new format)
            Instant instant = Instant.parse(dateString);
            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
            return dateTime.format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"));
        } catch (Exception e) {
            // Fall back to existing format if parsing fails
            return dateString;
        }
    }

    private String getStatusStyle(String status) {
        switch (status) {
            case "Pending": return "-fx-font-style: italic; -fx-text-fill: #FF9800;";
            case "Processing": return "-fx-font-style: italic; -fx-text-fill: #2196F3;";
            case "Shipped": return "-fx-font-style: italic; -fx-text-fill: #673AB7;";
            case "Delivered": return "-fx-font-style: italic; -fx-text-fill: #4CAF50;";
            case "Cancelled": return "-fx-font-style: italic; -fx-text-fill: #F44336;";
            default: return "-fx-font-style: italic; -fx-text-fill: #5a7d5a;";
        }
    }
}