package com.example.frontendoffarmers.admin;

import com.example.frontendoffarmers.customer.Item;
import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.util.*;

public class AdminInventoryManager {
    private final File itemsFile = new File("data/items.txt");
    private final List<Item> items = new ArrayList<>();
    private final VBox itemsListBox = new VBox(10);

    public void show(BorderPane root) {
        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(25));
        contentBox.setStyle("-fx-background-color: #f8fff8;");

        Label heading = StyleUtils.createTitleLabel("Inventory Management");

        loadItemsFromFile();
        refreshItemsUI();

        Button addItemBtn = StyleUtils.createStyledButton("Add New Item", true);
        addItemBtn.setOnAction(e -> showAddItemDialog(root));

        HBox headerBox = new HBox(10, heading, addItemBtn);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(0, 0, 20, 0));

        ScrollPane scrollPane = new ScrollPane(itemsListBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");

        contentBox.getChildren().addAll(headerBox, scrollPane);
        root.setCenter(contentBox);
    }

    private void refreshItemsUI() {
        itemsListBox.getChildren().clear();
        itemsListBox.setSpacing(15);
        itemsListBox.setPadding(new Insets(10));

        for (Item item : items) {
            HBox row = new HBox(20);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(15));
            row.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");

            // Item image
            try {
                ImageView imageView = new ImageView(new Image(new FileInputStream(item.getImagePath())));
                imageView.setFitWidth(80);
                imageView.setFitHeight(80);
                row.getChildren().add(imageView);
            } catch (Exception e) {
                ImageView placeholder = new ImageView();
                placeholder.setFitWidth(80);
                placeholder.setFitHeight(80);
                placeholder.setStyle("-fx-background-color: #e0e0e0;");
                row.getChildren().add(placeholder);
            }

            // Item details
            VBox detailsBox = new VBox(5);
            detailsBox.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(detailsBox, Priority.ALWAYS);

            Label nameLabel = new Label(item.getName() + " (" + item.getCategory().getDisplayName() + ")");
            nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

            Label detailsLabel = new Label(String.format("Price: $%.2f | Stock: %d", item.getPrice(), item.getQuantity()));
            detailsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a7d5a;");

            detailsBox.getChildren().addAll(nameLabel, detailsLabel);
            row.getChildren().add(detailsBox);

            // Action buttons
            HBox buttonBox = new HBox(10);
            buttonBox.setAlignment(Pos.CENTER_RIGHT);

            Button updateBtn = StyleUtils.createStyledButton("Update", false);
            updateBtn.setOnAction(e -> showUpdateItemDialog(row, item));

            Button deleteBtn = StyleUtils.createStyledButton("Delete", false);
            deleteBtn.setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828;");
            deleteBtn.setOnAction(e -> {
                items.remove(item);
                saveItemsToFile();
                refreshItemsUI();
            });

            buttonBox.getChildren().addAll(updateBtn, deleteBtn);
            row.getChildren().add(buttonBox);

            itemsListBox.getChildren().add(row);
        }
    }

    private void showAddItemDialog(BorderPane root) {
        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Add New Item");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/com/example/frontendoffarmers/style.css").toExternalForm());

        ComboBox<Item.Category> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(Item.Category.values());
        categoryCombo.setPromptText("Select Category");
        StyleUtils.styleComboBox(categoryCombo);

        TextField nameField = new TextField();
        nameField.setPromptText("Item name");
        StyleUtils.styleTextField(nameField);

        TextField priceField = new TextField();
        priceField.setPromptText("Price");
        StyleUtils.styleTextField(priceField);

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantity");
        StyleUtils.styleTextField(qtyField);

        TextField imagePathField = new TextField();
        imagePathField.setPromptText("Image path");
        StyleUtils.styleTextField(imagePathField);

        Button browseBtn = StyleUtils.createStyledButton("Browse", false);
        browseBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            File file = fc.showOpenDialog(root.getScene().getWindow());
            if (file != null) {
                imagePathField.setText(file.getAbsolutePath());
            }
        });

        GridPane grid = new GridPane();
        grid.setVgap(15);
        grid.setHgap(15);
        grid.setPadding(new Insets(20));
        grid.addRow(0, new Label("Category:"), categoryCombo);
        grid.addRow(1, new Label("Name:"), nameField);
        grid.addRow(2, new Label("Price:"), priceField);
        grid.addRow(3, new Label("Quantity:"), qtyField);
        grid.addRow(4, new Label("Image Path:"), imagePathField, browseBtn);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                try {
                    return new Item(
                            categoryCombo.getValue(),
                            nameField.getText(),
                            Double.parseDouble(priceField.getText()),
                            Integer.parseInt(qtyField.getText()),
                            imagePathField.getText()
                    );
                } catch (Exception e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Please fill all fields with valid values");
                    StyleUtils.setupAlert(alert);
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(item -> {
            items.add(item);
            saveItemsToFile();
            refreshItemsUI();
        });
    }

    private void showUpdateItemDialog(HBox parent, Item item) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Update Item");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/com/example/frontendoffarmers/style.css").toExternalForm());

        TextField priceField = new TextField(String.valueOf(item.getPrice()));
        StyleUtils.styleTextField(priceField);

        TextField qtyField = new TextField(String.valueOf(item.getQuantity()));
        StyleUtils.styleTextField(qtyField);

        TextField imagePathField = new TextField(item.getImagePath());
        StyleUtils.styleTextField(imagePathField);

        Button browseBtn = StyleUtils.createStyledButton("Browse", false);
        browseBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            File file = fc.showOpenDialog(parent.getScene().getWindow());
            if (file != null) {
                imagePathField.setText(file.getAbsolutePath());
            }
        });

        GridPane grid = new GridPane();
        grid.setVgap(15);
        grid.setHgap(15);
        grid.setPadding(new Insets(20));
        grid.addRow(0, new Label("Price:"), priceField);
        grid.addRow(1, new Label("Quantity:"), qtyField);
        grid.addRow(2, new Label("Image Path:"), imagePathField, browseBtn);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                try {
                    item.setPrice(Double.parseDouble(priceField.getText()));
                    item.setQuantity(Integer.parseInt(qtyField.getText()));
                    item.setImagePath(imagePathField.getText());
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter valid numbers");
                    StyleUtils.setupAlert(alert);
                    alert.showAndWait();
                }
            }
            return null;
        });

        dialog.showAndWait();
        saveItemsToFile();
        refreshItemsUI();
    }

    private void loadItemsFromFile() {
        items.clear();
        if (!itemsFile.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(itemsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("::");
                if (parts.length == 5) {
                    Item.Category cat = Item.Category.fromString(parts[0]);
                    Item item = new Item(cat, parts[1], Double.parseDouble(parts[2]),
                            Integer.parseInt(parts[3]), parts[4]);
                    items.add(item);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveItemsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(itemsFile))) {
            for (Item item : items) {
                writer.write(item.getCategory().getDisplayName() + "::" +
                        item.getName() + "::" +
                        item.getPrice() + "::" +
                        item.getQuantity() + "::" +
                        item.getImagePath());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}