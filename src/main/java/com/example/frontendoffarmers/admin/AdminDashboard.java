package com.example.frontendoffarmers.admin;

import com.example.frontendoffarmers.MainApplication;
import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboard {
    private BorderPane root;
    private Button ordersBtn;
    private Button inventoryBtn;
    private Button customersBtn;

    // Constants for file paths to maintain consistency
    private static final String ORDERS_FILE = "orders.txt";
    private static final String ITEMS_FILE = "data/items.txt";

    public void show(Stage stage) {
        this.root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fff8;");

        createSidebar();
        showDefaultContent();

        Scene scene = new Scene(root, 1200, 750);
        stage.setScene(scene);
        stage.setTitle("Farmers Bridge - Admin Dashboard");
        stage.show();
    }

    private void createSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPadding(new Insets(20, 15, 20, 15));
        sidebar.setStyle("-fx-background-color: #e8f5e9;");
        sidebar.setPrefWidth(240);
        sidebar.setSpacing(15);

        // Dashboard Header
        Label dashboardTitle = new Label("Admin Dashboard");
        dashboardTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        dashboardTitle.setTextFill(Color.web("#2e5339"));
        dashboardTitle.setPadding(new Insets(0, 0, 20, 5));

        // Admin Info Section
        HBox adminInfo = StyleUtils.createUserInfoBox("Administrator", "admin@farmersbridge.com");

        // Navigation Buttons
        VBox navButtons = new VBox(8);
        navButtons.setPadding(new Insets(10, 0, 20, 0));

        ordersBtn = createSidebarButton("Manage Orders", "/com/example/frontendoffarmers/Images/order.jpeg", true);
        inventoryBtn = createSidebarButton("Manage Inventory", "/com/example/frontendoffarmers/Images/inventory.jpg", false);
        customersBtn = createSidebarButton("Accounts Manager", "/com/example/frontendoffarmers/Images/customer.jpeg", false);

        ordersBtn.setOnAction(e -> {
            updateActiveButton(ordersBtn);
            new AdminOrderManager().show(root);
        });
        inventoryBtn.setOnAction(e -> {
            updateActiveButton(inventoryBtn);
            new AdminInventoryManager().show(root);
        });
        customersBtn.setOnAction(e -> {
            updateActiveButton(customersBtn);
            new AdminCustomerManager().show(root);
        });

        navButtons.getChildren().addAll(ordersBtn, inventoryBtn, customersBtn);

        // Logout Button
        Button logoutBtn = StyleUtils.createStyledButton("Logout", false);
        logoutBtn.setGraphic(StyleUtils.loadImage("/com/example/frontendoffarmers/Images/logout.jpeg", 20, 20));
        logoutBtn.setPrefWidth(200);
        logoutBtn.setOnAction(e -> {
            new MainApplication().start(new Stage());
            ((Stage) logoutBtn.getScene().getWindow()).close();
        });

        sidebar.getChildren().addAll(dashboardTitle, adminInfo, navButtons, new Separator(), logoutBtn);
        root.setLeft(sidebar);
    }

    private void showDefaultContent() {
        VBox contentBox = new VBox(30);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(50));
        contentBox.setStyle("-fx-background-color: #f8f9fa;");

        // Welcome card
        VBox welcomeCard = new VBox(20);
        welcomeCard.setAlignment(Pos.CENTER);
        welcomeCard.setPadding(new Insets(30, 40, 40, 40));
        welcomeCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 5);");
        welcomeCard.setMaxWidth(600);

        ImageView adminImage = new ImageView(new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/Images/admin.png")));
        adminImage.setFitWidth(180);
        adminImage.setFitHeight(180);
        adminImage.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label welcomeLabel = new Label("Welcome to Admin Dashboard");
        welcomeLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Label instructionLabel = new Label("Use the sidebar to manage different aspects of the system");
        instructionLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #6c757d;");

        // Get dynamic stats
        int pendingOrders = countOrdersByStatus("Pending");
        int lowStockItems = countLowStockItems(5); // Items with less than 5 in stock
        int activeDeliveries = countOrdersByStatus("Shipped"); // Assuming "Shipped" means in delivery

        // Quick stats grid
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        statsGrid.setAlignment(Pos.CENTER);

        String[] stats = {"Pending Orders", "Low Stock Items", "Active Deliveries"};
        String[] values = {String.valueOf(pendingOrders), String.valueOf(lowStockItems), String.valueOf(activeDeliveries)};
        String[] colors = {"#4e73df", "#1cc88a", "#36b9cc"};

        for (int i = 0; i < stats.length; i++) {
            VBox statCard = createStatCard(stats[i], values[i], colors[i]);
            statsGrid.add(statCard, i, 0);
        }

        welcomeCard.getChildren().addAll(adminImage, welcomeLabel, instructionLabel, statsGrid);
        contentBox.getChildren().add(welcomeCard);
        root.setCenter(contentBox);
    }

    private int countOrdersByStatus(String status) {
        try {
            File orderFile = new File(ORDERS_FILE);
            if (!orderFile.exists()) return 0;

            int count = 0;
            try (BufferedReader reader = new BufferedReader(new FileReader(orderFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split("::");

                    // Check both old and new format
                    String currentStatus = "";
                    if (parts.length >= 8) { // New format
                        currentStatus = parts[5].trim(); // status is at index 5
                    } else if (parts.length >= 4) { // Old format
                        currentStatus = parts[3].trim(); // status is at index 3
                    }

                    if (currentStatus.equalsIgnoreCase(status)) {
                        count++;
                    }
                }
            }
            return count;
        } catch (IOException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int countLowStockItems(int threshold) {
        File itemsFile = new File(ITEMS_FILE);
        if (!itemsFile.exists()) return 0;

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(itemsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("::");
                if (parts.length >= 4) { // Ensure we have quantity field
                    try {
                        int quantity = Integer.parseInt(parts[3]);
                        if (quantity < threshold) {
                            count++;
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid quantity entries
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return count;
    }

    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20, 25, 20, 25));
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: rgba(255,255,255,0.9);");

        card.getChildren().addAll(valueLabel, titleLabel);
        return card;
    }

    private Button createSidebarButton(String text, String iconPath, boolean isActive) {
        ImageView icon = StyleUtils.loadImage(iconPath, 24, 24);

        Button button = new Button(text, icon);
        button.setPrefWidth(200);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setContentDisplay(ContentDisplay.LEFT);
        button.setPadding(new Insets(12, 0, 12, 15));
        button.setGraphicTextGap(15);
        button.setStyle(getButtonStyle(isActive));

        if (!isActive) {
            button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #d8edd8; -fx-text-fill: #1e4329; " +
                    "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8;"));
            button.setOnMouseExited(e -> button.setStyle(getButtonStyle(false)));
        }

        return button;
    }

    private void updateActiveButton(Button activeButton) {
        ordersBtn.setStyle(getButtonStyle(false));
        inventoryBtn.setStyle(getButtonStyle(false));
        customersBtn.setStyle(getButtonStyle(false));

        activeButton.setStyle(getButtonStyle(true));
    }

    private String getButtonStyle(boolean isActive) {
        if (isActive) {
            return "-fx-background-color: #c8e6c9; -fx-text-fill: #1e4329; " +
                    "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8;";
        } else {
            return "-fx-background-color: transparent; -fx-text-fill: #2e5339; " +
                    "-fx-font-size: 14px; -fx-font-weight: bold;";
        }
    }
}