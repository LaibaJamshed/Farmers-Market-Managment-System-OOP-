package com.example.frontendoffarmers;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StyleUtils {
    public static final String DEFAULT_AVATAR_STYLE =
            "-fx-background-color: #c8e6c9; " +
                    "-fx-shape: \"M 50 25 C 50 38.807 38.807 50 25 50 C 11.193 50 0 38.807 0 25 C 0 11.193 11.193 0 25 0 C 38.807 0 50 11.193 50 25 Z\";";


    public static void setupAlert(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #f8fff8;");

        // Add null checks before styling elements
        dialogPane.lookupAll(".label").forEach(node ->
                node.setStyle("-fx-font-size: 14px; -fx-text-fill: #2e5339;")
        );

        // Style the header panel if it exists
        Node headerPanel = dialogPane.lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #e8f5e9;");

            Node headerLabel = dialogPane.lookup(".header-panel .label");
            if (headerLabel != null) {
                headerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");
            }
        }
    }

    public static Button createStyledButton(String text, boolean isPrimary) {
        Button button = new Button(text);
        if (isPrimary) {
            button.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 5;");
            button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #3e8e41; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 5;"));
            button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 5;"));
        } else {
            button.setStyle("-fx-background-color: #d8edd8; -fx-text-fill: #2e5339; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 5;");
            button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #c8e6c9; -fx-text-fill: #1e4329; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 5;"));
            button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #d8edd8; -fx-text-fill: #2e5339; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 5;"));
        }
        return button;
    }

    public static Label createTitleLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        label.setTextFill(Color.web("#2e5339"));
        label.setPadding(new Insets(0, 0, 20, 0));
        return label;
    }

    public static HBox createUserInfoBox(String username, String email) {
        HBox userInfo = new HBox(10);
        userInfo.setAlignment(Pos.CENTER_LEFT);
        userInfo.setPadding(new Insets(0, 0, 20, 5));
        userInfo.setStyle("-fx-background-color: #d8edd8; -fx-background-radius: 10; -fx-padding: 10;");

        ImageView userAvatar = createAvatarImage();
        userAvatar.setFitWidth(50);
        userAvatar.setFitHeight(50);

        VBox userText = new VBox(2);
        Label userName = new Label(username);
        userName.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        userName.setTextFill(Color.web("#2e5339"));
        Label userEmail = new Label(email);
        userEmail.setFont(Font.font("Arial", 12));
        userEmail.setTextFill(Color.web("#5a7d5a"));
        userText.getChildren().addAll(userName, userEmail);

        userInfo.getChildren().addAll(userAvatar, userText);
        return userInfo;
    }

    private static ImageView createAvatarImage() {
        ImageView imageView = new ImageView();
        try {
            // Try loading from resources first
            Image img = new Image(StyleUtils.class.getResourceAsStream("/com/example/frontendoffarmers/Images/profile.jpeg"));
            if (img != null && !img.isError()) {
                imageView.setImage(img);
                return imageView;
            }
        } catch (Exception e) {
            System.err.println("Could not load profile image from resources: " + e.getMessage());
        }

        // Fallback to styled circle
        imageView.setStyle(DEFAULT_AVATAR_STYLE);
        return imageView;
    }

    public static void styleTextField(TextField textField) {
        textField.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 5; -fx-padding: 8;");
        textField.setMinHeight(35);
    }

    public static void styleComboBox(ComboBox<?> comboBox) {
        comboBox.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 5; -fx-padding: 5;");
        comboBox.setMinHeight(35);
    }

    public static ImageView loadImage(String path, double width, double height) {
        try {
            Image img = new Image(StyleUtils.class.getResourceAsStream(path));
            ImageView imgView = new ImageView(img);
            imgView.setFitWidth(width);
            imgView.setFitHeight(height);
            imgView.setPreserveRatio(true);
            return imgView;
        } catch (Exception e) {
            System.err.println("Image not found: " + path);
            return new ImageView();
        }
    }
    public static void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        StyleUtils.setupAlert(alert);
        alert.showAndWait();
    }
}