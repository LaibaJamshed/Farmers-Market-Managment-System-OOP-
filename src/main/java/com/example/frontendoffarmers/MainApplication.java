package com.example.frontendoffarmers;

import com.example.frontendoffarmers.admin.AdminLoginScreen;
import com.example.frontendoffarmers.customer.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Farmers Bridge");

        // Root Layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fff8;");
        root.setPadding(new Insets(20));

        // Center VBox
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);

        // Logo
        ImageView logoView = new ImageView(new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/Images/basket.png")));
        logoView.setFitHeight(120);
        logoView.setFitWidth(120);

        Label appTitle = new Label("Farmers Bridge");
        appTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Label slogan = new Label("Freshness at your doorstep");
        slogan.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a7d5a;");

        // Login Fields
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setMaxWidth(250);
        emailField.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(250);
        passwordField.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0;");

        Button loginButton = StyleUtils.createStyledButton("Login", true);
        loginButton.setPrefWidth(250);
        loginButton.setOnAction(e -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();

            if (CustomerAuth.login(email, password)) {
                if (!CustomerSession.isAccountActive()) {
                    StyleUtils.showAlert("Account Blocked",
                            "Your account is currently blocked. Please contact support.",
                            Alert.AlertType.ERROR);
                    CustomerSession.logout();
                } else {
                    CustomerDashboard.getInstance().show(primaryStage);
                }
            } else {
                StyleUtils.showAlert("Login Failed", "Invalid email or password", Alert.AlertType.ERROR);
            }
        });

        // Signup option
        Label signupLabel = new Label("Don't have an account?");
        signupLabel.setStyle("-fx-text-fill: #5a7d5a;");
        Button signupButton = StyleUtils.createStyledButton("Sign Up", false);
        signupButton.setOnAction(e -> new RegisterScreen().show(primaryStage));
        HBox signupBox = new HBox(5, signupLabel, signupButton);
        signupBox.setAlignment(Pos.CENTER);

        centerBox.getChildren().addAll(logoView, appTitle, slogan, emailField, passwordField, loginButton, signupBox);
        root.setCenter(centerBox);

        // Footer - Admin login
        Button adminLoginButton = StyleUtils.createStyledButton("Admin Login", false);
        adminLoginButton.setOnAction(e -> new AdminLoginScreen().show(primaryStage));
        HBox footer = new HBox(adminLoginButton);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(10));
        root.setBottom(footer);

        Scene scene = new Scene(root, 600, 500);
        scene.getStylesheets().add(getClass().getResource("/com/example/frontendoffarmers/style.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}