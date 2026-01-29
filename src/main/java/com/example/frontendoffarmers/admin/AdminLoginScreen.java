package com.example.frontendoffarmers.admin;

import com.example.frontendoffarmers.MainApplication;
import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminLoginScreen {
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: rgba(232, 245, 233, 0.85);");

        // Left panel - now more compact (300px)
        VBox leftPanel = new VBox(15);  // Reduced spacing
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(330);  // Reduced from 400 to 300
        leftPanel.setMinWidth(330);

        // Background image for left panel only
        try {
            Image bgImage = new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/Images/bg.png"));
            BackgroundImage backgroundImg = new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, false, true)
            );
            leftPanel.setBackground(new Background(backgroundImg));
        } catch (Exception e) {
            leftPanel.setStyle("-fx-background-color: rgba(232, 245, 233, 0.85);");
            System.err.println("Background image not found, using fallback color");
        }

        // Left panel content
        ImageView logoView;
        try {
            Image logoImage = new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/images/basket.png"));
            logoView = new ImageView(logoImage);
        } catch (Exception e) {
            logoView = new ImageView();
            logoView.setStyle(StyleUtils.DEFAULT_AVATAR_STYLE);
        }
        logoView.setFitWidth(150);
        logoView.setFitHeight(150);

        Label adminLabel = new Label("Admin Portal");
        adminLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Label infoLabel = new Label("Manage inventory, orders, and deliveries");
        infoLabel.setStyle("-fx-font-size: 15px; -fx-text-fill: #5a7d5a;");
        infoLabel.setWrapText(true);
        infoLabel.setAlignment(Pos.CENTER);

        leftPanel.getChildren().addAll(logoView, adminLabel, infoLabel);

        // Login form - more compact
        VBox loginForm = new VBox(10);  // Reduced spacing
        loginForm.setAlignment(Pos.CENTER);
        loginForm.setPadding(new Insets(20));  // Reduced padding
        loginForm.setStyle("-fx-background-color: rgba(255, 255, 255, 0.9); -fx-background-radius: 10;");
        loginForm.setMaxWidth(300);  // Reduced from 350

        // Logo above login form
        ImageView formLogoView;
        try {
            Image formLogoImage = new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/images/admin.png"));
            formLogoView = new ImageView(formLogoImage);
        } catch (Exception e) {
            formLogoView = new ImageView();
            formLogoView.setStyle(StyleUtils.DEFAULT_AVATAR_STYLE);
        }
        formLogoView.setFitWidth(60);  // Smaller logo
        formLogoView.setFitHeight(60);

        Label loginLabel = new Label("Admin Login");
        loginLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(200);  // Narrower fields
        StyleUtils.styleTextField(usernameField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(200);
        StyleUtils.styleTextField(passwordField);

        Button loginBtn = StyleUtils.createStyledButton("Login", true);
        loginBtn.setPrefWidth(180);  // Narrower buttons
        loginBtn.setOnAction(e -> handleLogin(stage, usernameField, passwordField));

        Button backBtn = StyleUtils.createStyledButton("Back", false);
        backBtn.setPrefWidth(180);
        backBtn.setOnAction(e -> new MainApplication().start(stage));

        loginForm.getChildren().addAll(formLogoView, loginLabel, usernameField, passwordField, loginBtn, backBtn);

        // Right panel
        StackPane rightPanel = new StackPane();
        rightPanel.setPadding(new Insets(30));  // Reduced padding
        rightPanel.setStyle("-fx-background-color: rgba(232, 245, 233, 0.85);");
        rightPanel.getChildren().add(loginForm);

        root.setLeft(leftPanel);
        root.setCenter(rightPanel);

        // Reduced window size to 800x550
        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.setTitle("Admin Login - Farmers Bridge");
        stage.show();
    }

    private void handleLogin(Stage stage, TextField usernameField, TextField passwordField) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        if (username.equals(ADMIN_USER) && password.equals(ADMIN_PASS)) {
            new AdminDashboard().show(stage);
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Incorrect admin credentials.");
            StyleUtils.setupAlert(alert);
            alert.showAndWait();
        }
    }
}