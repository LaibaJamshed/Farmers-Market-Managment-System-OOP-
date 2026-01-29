package com.example.frontendoffarmers;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

public class RegisterScreen {

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: rgba(232, 245, 233, 0.85);");

        // Left panel (same as AdminLogin)
        VBox leftPanel = new VBox(15);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(330);
        leftPanel.setMinWidth(330);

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
        }

        ImageView logoView;
        try {
            Image logoImage = new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/images/basket.png"));
            logoView = new ImageView(logoImage);
        } catch (Exception e) {
            logoView = new ImageView();
            logoView.setStyle("-fx-border-color: gray; -fx-background-color: lightgray;");
        }
        logoView.setFitWidth(150);
        logoView.setFitHeight(150);

        Label titleLabel = new Label("Join Farmers Bridge");
        titleLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");

        Label infoLabel = new Label("Create your account to explore fresh deals");
        infoLabel.setStyle("-fx-font-size: 15px; -fx-text-fill: #5a7d5a;");
        infoLabel.setWrapText(true);
        infoLabel.setAlignment(Pos.CENTER);

        leftPanel.getChildren().addAll(logoView, titleLabel, infoLabel);

        // Right panel - registration form
        VBox formBox = new VBox(10);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.9); -fx-background-radius: 10;");
        formBox.setMaxWidth(320);

        Label formTitle = StyleUtils.createTitleLabel("Register");

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        StyleUtils.styleTextField(firstNameField);

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");
        StyleUtils.styleTextField(lastNameField);

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");
        StyleUtils.styleTextField(phoneField);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        StyleUtils.styleTextField(emailField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        StyleUtils.styleTextField(passwordField);

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        StyleUtils.styleTextField(confirmPasswordField);

        Button registerBtn = StyleUtils.createStyledButton("Register", true);
        registerBtn.setPrefWidth(180);
        registerBtn.setOnAction(e -> {
            String first = firstNameField.getText().trim();
            String last = lastNameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            String pass = passwordField.getText();
            String confirmPass = confirmPasswordField.getText();

            if (first.isEmpty() || last.isEmpty() || phone.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                showAlert("All fields are required.");
                return;
            }

            if (!pass.equals(confirmPass)) {
                showAlert("Passwords do not match.");
                return;
            }

            if (emailExists(email)) {
                showAlert("Email already registered.");
                return;
            }

            saveUser(first, last, phone, email, pass);
            showAlert("Registration successful! Please log in.");
            new MainApplication().start(stage);
        });

        Button backBtn = StyleUtils.createStyledButton("Back to Login", false);
        backBtn.setPrefWidth(180);
        backBtn.setOnAction(e -> new MainApplication().start(stage));

        formBox.getChildren().addAll(
                formTitle,
                firstNameField,
                lastNameField,
                phoneField,
                emailField,
                passwordField,
                confirmPasswordField,
                registerBtn,
                backBtn
        );

        StackPane rightPanel = new StackPane();
        rightPanel.setPadding(new Insets(30));
        rightPanel.setStyle("-fx-background-color: rgba(232, 245, 233, 0.85);");
        rightPanel.getChildren().add(formBox);

        root.setLeft(leftPanel);
        root.setCenter(rightPanel);

        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.setTitle("Register - Farmers Bridge");
        stage.show();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        StyleUtils.setupAlert(alert);
        alert.showAndWait();
    }

    private boolean emailExists(String email) {
        try {
            File file = new File("customers.txt");
            if (!file.exists()) return false;

            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().split("::");
                if (parts.length > 3 && parts[3].equalsIgnoreCase(email)) {
                    scanner.close();
                    return true;
                }
            }
            scanner.close();
        } catch (Exception e) {
            System.out.println("Error checking email: " + e.getMessage());
        }
        return false;
    }

    private void saveUser(String first, String last, String phone, String email, String pass) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter("customers.txt", true));
            writer.write(first + "::" + last + "::" + phone + "::" + email + "::" + pass);
            writer.newLine();
            writer.close();
        } catch (Exception e) {
            System.out.println("Error saving user: " + e.getMessage());
        }
    }
}