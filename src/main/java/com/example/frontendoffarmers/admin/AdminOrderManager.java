package com.example.frontendoffarmers.admin;

import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.io.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminOrderManager {
    private final File orderFile = new File("orders.txt");
    private final File deliveryFile = new File("deliveries.txt");
    private List<EnhancedOrder> orders;
    private TabPane tabPane;
    private Tab allTab, pendingTab, processingTab, shippedTab, deliveredTab, cancelledTab;

    public void show(BorderPane root) {
        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(25));
        contentBox.setStyle("-fx-background-color: #f8fff8;");

        Label heading = StyleUtils.createTitleLabel("Order & Delivery Management");

        // Initialize tabs
        tabPane = new TabPane();

        allTab = new Tab("All Orders");
        pendingTab = new Tab("Pending");
        processingTab = new Tab("Processing");
        shippedTab = new Tab("Shipped");
        deliveredTab = new Tab("Delivered");
        cancelledTab = new Tab("Cancelled");

        tabPane.getTabs().addAll(allTab, pendingTab, processingTab, shippedTab, deliveredTab, cancelledTab);
        tabPane.setStyle("-fx-background-color: #f0fff0;");
        String tabStyle =
                "-fx-background-color: #e0ffe0; " + // Light pastel green
                        "-fx-border-color: #c0e0c0; " +    // Slightly darker border
                        "-fx-border-radius: 5 5 0 0; " +   // Rounded top corners
                        "-fx-background-radius: 5 5 0 0; " +
                        "-fx-padding: 5 10; " +
                        "-fx-font-family: 'Arial'; " +
                        "-fx-font-size: 14px;";

        String tabSelectedStyle =
                "-fx-background-color: #c0e0c0; " + // Darker pastel green for selected tab
                        "-fx-border-color: #a0c0a0; " +
                        "-fx-border-radius: 5 5 0 0; " +
                        "-fx-background-radius: 5 5 0 0; " +
                        "-fx-padding: 5 10; " +
                        "-fx-font-weight: bold;";
        for (Tab tab : tabPane.getTabs()) {
            tab.setStyle(tabStyle);
        }

        // When a tab is selected, change its style
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (oldTab != null) {
                oldTab.setStyle(tabStyle);
            }
            if (newTab != null) {
                newTab.setStyle(tabSelectedStyle);
            }
        });

        // Initialize with first tab selected
        if (!tabPane.getTabs().isEmpty()) {
            tabPane.getTabs().get(0).setStyle(tabSelectedStyle);
        }

        // TabPane content area style
        tabPane.setStyle("-fx-background-color: #f8fff8; -fx-border-color: #c0e0c0;");

        // Load all orders
        this.orders = loadOrders();

        // Create content for each tab
        refreshAllTabs();

        contentBox.getChildren().addAll(heading, tabPane);

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");
        root.setCenter(scrollPane);
    }

    private void refreshAllTabs() {
        allTab.setContent(createOrderList(orders, "All"));
        pendingTab.setContent(createOrderList(orders, "Pending"));
        processingTab.setContent(createOrderList(orders, "Processing"));
        shippedTab.setContent(createOrderList(orders, "Shipped"));
        deliveredTab.setContent(createOrderList(orders, "Delivered"));
        cancelledTab.setContent(createOrderList(orders, "Cancelled"));
    }

    private ScrollPane createOrderList(List<EnhancedOrder> orders, String filterStatus) {
        VBox ordersBox = new VBox(15);
        ordersBox.setPadding(new Insets(15));

        for (EnhancedOrder order : orders) {
            if (filterStatus.equals("All") || order.status.equals(filterStatus)) {
                ordersBox.getChildren().add(createOrderCard(order));
            }
        }

        if (ordersBox.getChildren().isEmpty()) {
            Label emptyLabel = new Label("No " + filterStatus.toLowerCase() + " orders found.");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #5a7d5a;");
            ordersBox.getChildren().add(emptyLabel);
        }

        ScrollPane scrollPane = new ScrollPane(ordersBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");
        return scrollPane;
    }

    private VBox createOrderCard(EnhancedOrder order) {
        VBox orderBox = new VBox(10);
        orderBox.setPadding(new Insets(15));
        orderBox.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        // Order header with ID and date
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        // Handle both old and new order formats
        String displayOrderId = order.orderId != null && !order.orderId.isEmpty() ?
                order.orderId : "ORD" + System.currentTimeMillis() % 10000;
        String displayDate = order.orderDate != null && !order.orderDate.isEmpty() ?
                order.orderDate : LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));

        Label orderIdLabel = new Label("Order #" + displayOrderId);
        orderIdLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Label dateLabel = new Label("Placed: " + displayDate);
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a7d5a;");

        headerBox.getChildren().addAll(orderIdLabel, dateLabel);

        // Customer info
        HBox customerBox = new HBox(10);
        customerBox.setAlignment(Pos.CENTER_LEFT);

        ImageView customerIcon = new ImageView(new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/Images/profile.jpeg")));
        customerIcon.setFitWidth(40);
        customerIcon.setFitHeight(40);

        // Fixed: Prioritize showing email if available, then name
        String customerDisplay = order.customerEmail != null && !order.customerEmail.isEmpty() ?
                order.customerEmail :
                (order.customerName != null && !order.customerName.isEmpty() ?
                        order.customerName : "Unknown Customer");

        Label customerLabel = new Label("Customer: " + customerDisplay);
        customerLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2e5339;");

        customerBox.getChildren().addAll(customerIcon, customerLabel);

        // Order items
        VBox itemsBox = new VBox(5);
        itemsBox.setPadding(new Insets(10, 0, 10, 0));

        Label itemsTitle = new Label("Order Items:");
        itemsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #5a7d5a;");
        itemsBox.getChildren().add(itemsTitle);

        if (order.items != null && !order.items.isEmpty()) {
            String[] itemEntries = order.items.split(";");
            for (String entry : itemEntries) {
                if (!entry.trim().isEmpty()) {
                    String[] details = entry.split("\\*");
                    if (details.length == 3) {
                        HBox itemRow = new HBox(10);
                        itemRow.setAlignment(Pos.CENTER_LEFT);

                        Label itemLabel = new Label("• " + details[0] + " × " + details[1] + " ($" + details[2] + " each)");
                        itemLabel.setStyle("-fx-font-size: 14px;");
                        itemRow.getChildren().add(itemLabel);
                        itemsBox.getChildren().add(itemRow);
                    }
                }
            }
        }

        // Order summary
        HBox summaryBox = new HBox(20);
        summaryBox.setAlignment(Pos.CENTER_LEFT);

        Label totalLabel = new Label("Total: $" + order.total);
        totalLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e5339;");

        // Status with color coding
        Label statusLabel = new Label("Status: " + order.status);
        statusLabel.setStyle(getStatusStyle(order.status));

        summaryBox.getChildren().addAll(totalLabel, statusLabel);

        // Status control and delivery assignment
        HBox controlBox = new HBox(10);
        controlBox.setAlignment(Pos.CENTER_LEFT);

        // Status update
        ComboBox<String> statusDropdown = new ComboBox<>();
        statusDropdown.getItems().addAll(getAllowedStatuses(order.status));
        statusDropdown.setValue(order.status);
        StyleUtils.styleComboBox(statusDropdown);

        statusDropdown.setOnAction(e -> {
            String newStatus = statusDropdown.getValue();
            if (validateStatusChange(order.status, newStatus)) {
                order.status = newStatus;
                order.statusHistory += LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd HH:mm")) +
                        ": Changed to " + newStatus + "\n";
                saveOrders(orders);
                refreshAllTabs();
            } else {
                statusDropdown.setValue(order.status);
                Alert alert = new Alert(Alert.AlertType.WARNING,
                        "Invalid status transition from " + order.status + " to " + newStatus);
                StyleUtils.setupAlert(alert);
                alert.showAndWait();
            }
        });

        // Delivery assignment (only for Processing/Shipped orders)
        if (order.status.equals("Processing") || order.status.equals("Shipped")) {
            TextField driverField = new TextField();
            driverField.setPromptText("Driver Name");
            driverField.setText(order.driver);
            StyleUtils.styleTextField(driverField);

            DatePicker deliveryDatePicker = new DatePicker();
            deliveryDatePicker.setPromptText("Delivery Date");

            Button assignBtn = StyleUtils.createStyledButton("Assign", false);
            assignBtn.setOnAction(e -> {
                order.driver = driverField.getText();
                saveOrders(orders);
                refreshAllTabs();
            });

            controlBox.getChildren().addAll(
                    new Label("Update Status:"), statusDropdown,
                    new Label("Driver:"), driverField,
                    new Label("Delivery Date:"), deliveryDatePicker,
                    assignBtn
            );
        } else {
            controlBox.getChildren().addAll(
                    new Label("Update Status:"), statusDropdown
            );
        }

        // Status history
        TextArea historyArea = new TextArea(order.statusHistory);
        historyArea.setEditable(false);
        historyArea.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a7d5a;");
        historyArea.setPrefHeight(60);

        orderBox.getChildren().addAll(
                headerBox, customerBox, new Separator(),
                itemsBox, new Separator(),
                summaryBox, controlBox,
                new Label("Status History:"), historyArea
        );

        return orderBox;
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

    private List<String> getAllowedStatuses(String currentStatus) {
        List<String> allowed = new ArrayList<>();
        allowed.add(currentStatus);

        switch (currentStatus) {
            case "Pending":
                allowed.add("Processing");
                allowed.add("Cancelled");
                break;
            case "Processing":
                allowed.add("Shipped");
                allowed.add("Cancelled");
                break;
            case "Shipped":
                allowed.add("Delivered");
                break;
            case "Delivered":
            case "Cancelled":
                break;
        }
        return allowed;
    }

    private boolean validateStatusChange(String oldStatus, String newStatus) {
        if (oldStatus.equals(newStatus)) return true;

        switch (oldStatus) {
            case "Pending":
                return newStatus.equals("Processing") || newStatus.equals("Cancelled");
            case "Processing":
                return newStatus.equals("Shipped") || newStatus.equals("Cancelled");
            case "Shipped":
                return newStatus.equals("Delivered");
            default:
                return false;
        }
    }

    private List<EnhancedOrder> loadOrders() {
        List<EnhancedOrder> orders = new ArrayList<>();
        if (!orderFile.exists()) return orders;

        try (BufferedReader reader = new BufferedReader(new FileReader(orderFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split("::");
                EnhancedOrder order;

                // Handle new format (orderId::customerEmail::timestamp::total::paymentStatus::status::items::customerName)
                if (parts.length >= 8) {
                    order = new EnhancedOrder(
                            parts[7], // customerName
                            parts[6], // items
                            parts[3], // total
                            parts[5]  // status
                    );
                    order.orderId = parts[0];
                    order.customerEmail = parts[1];
                    order.orderDate = formatDateFromTimestamp(parts[2]);
                    order.paymentStatus = parts[4];
                }
                // Handle old format
                else if (parts.length >= 4) {
                    order = new EnhancedOrder(
                            parts[0], // customerName
                            parts[1], // items
                            parts[2], // total
                            parts[3]  // status
                    );
                    if (parts.length > 4) order.orderId = parts[4];
                    if (parts.length > 5) order.orderDate = parts[5];
                    if (parts.length > 6) order.statusHistory = parts[6];
                    if (parts.length > 7) order.driver = parts[7];
                } else {
                    continue; // Skip malformed lines
                }

                orders.add(order);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return orders;
    }

    private String formatDateFromTimestamp(String timestamp) {
        try {
            Instant instant = Instant.parse(timestamp);
            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
            return dateTime.format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"));
        } catch (Exception e) {
            return LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        }
    }

    private void saveOrders(List<EnhancedOrder> orders) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(orderFile))) {
            for (EnhancedOrder o : orders) {
                writer.write(String.join("::",
                        o.orderId != null ? o.orderId : "",
                        o.customerEmail != null ? o.customerEmail : "",
                        LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toString(),
                        o.total,
                        o.paymentStatus != null ? o.paymentStatus : "",
                        o.status,
                        o.items,
                        o.customerName
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class EnhancedOrder {
        String customerName, items, total, status;
        String orderId = generateOrderId();
        String orderDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        String statusHistory;
        String driver = "";
        String customerEmail;  // New field
        String paymentStatus;  // New field

        public EnhancedOrder(String customerName, String items, String total, String status) {
            this.customerName = customerName;
            this.items = items;
            this.total = total;
            this.status = status;
            this.statusHistory = orderDate + ": Order created as " + status + "\n";
        }

        private static String generateOrderId() {
            return "ORD" + System.currentTimeMillis() % 10000;
        }
    }
}