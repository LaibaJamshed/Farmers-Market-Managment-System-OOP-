package com.example.frontendoffarmers.customer;

import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AccountView {
    private static final String CUSTOMERS_FILE = "customers.txt";
    private static final String DELIMITER = "::";
    private BorderPane root;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField emailField;
    private PasswordField currentPasswordField;
    private PasswordField newPasswordField;
    private PasswordField confirmPasswordField;
    private TextField phoneField;
    private TextArea addressArea;
    private Label statusDisplay;

    public void show(BorderPane root) {
        this.root = root;

        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(25));
        mainContent.setStyle("-fx-background-color: #f8fff8;");

        // Left side - Form (70% width)
        VBox formBox = new VBox(20);
        formBox.setPrefWidth(root.getWidth() * 0.7);

        Label titleLabel = StyleUtils.createTitleLabel("My Account");
        GridPane formGrid = createFormGrid();
        formBox.getChildren().addAll(titleLabel, formGrid);

        // Right side - Profile Picture (30% width)
        VBox profileBox = new VBox(20);
        profileBox.setAlignment(Pos.TOP_CENTER);
        profileBox.setPadding(new Insets(20));
        profileBox.setPrefWidth(root.getWidth() * 0.3);
        profileBox.setStyle("-fx-background-color: transparent;");

        // Profile Picture Section
        createProfilePictureSection(profileBox);

        mainContent.getChildren().addAll(formBox, profileBox);

        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");
        root.setCenter(scrollPane);
    }

    private void createProfilePictureSection(VBox profileBox) {
        // Create circular profile picture
        ImageView profileImageView = new ImageView();
        profileImageView.setFitWidth(150);
        profileImageView.setFitHeight(150);
        profileImageView.setPreserveRatio(true);

        try {
            Image UserImage = new Image(getClass().getResourceAsStream("/com/example/frontendoffarmers/Images/User_icon.jpeg"));
            profileImageView.setImage(UserImage);
        } catch (Exception e) {
            profileImageView.setStyle("-fx-background-color: #e0e0e0;");
            System.out.println("Dummy profile image not found, using placeholder");
        }

        Circle clip = new Circle(75, 75, 75);
        profileImageView.setClip(clip);

        profileBox.getChildren().addAll(profileImageView);
        profileBox.setPadding(new Insets(20));
    }

    private GridPane createFormGrid() {
        GridPane formGrid = new GridPane();
        formGrid.setHgap(20);
        formGrid.setVgap(15);
        formGrid.setPadding(new Insets(20));
        formGrid.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-border-color: #e0e0e0; -fx-border-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 8, 0, 0, 2);");

        // Load current user data
        String currentEmail = CustomerSession.getLoggedInCustomerEmail();
        Customer customer = loadCustomerData(currentEmail);

        // Personal Info Section
        Label personalInfoLabel = new Label("Personal Information");
        personalInfoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        personalInfoLabel.setTextFill(Color.web("#2e5339"));
        formGrid.add(personalInfoLabel, 0, 0, 2, 1);

        // First Name Field
        Label firstNameLabel = new Label("First Name:");
        firstNameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        firstNameField = new TextField(customer.getFirstName());
        StyleUtils.styleTextField(firstNameField);
        formGrid.add(firstNameLabel, 0, 1);
        formGrid.add(firstNameField, 1, 1);

        // Last Name Field
        Label lastNameLabel = new Label("Last Name:");
        lastNameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        lastNameField = new TextField(customer.getLastName());
        StyleUtils.styleTextField(lastNameField);
        formGrid.add(lastNameLabel, 0, 2);
        formGrid.add(lastNameField, 1, 2);

        // Email Field
        Label emailLabel = new Label("Email:");
        emailLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        emailField = new TextField(customer.getEmail());
        StyleUtils.styleTextField(emailField);
        formGrid.add(emailLabel, 0, 3);
        formGrid.add(emailField, 1, 3);

        // Password Change Section
        Label passwordLabel = new Label("Change Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        passwordLabel.setTextFill(Color.web("#2e5339"));
        formGrid.add(passwordLabel, 0, 4, 2, 1);

        // Current Password
        Label currentPasswordLabel = new Label("Current Password:");
        currentPasswordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Enter current password");
        StyleUtils.styleTextField(currentPasswordField);
        formGrid.add(currentPasswordLabel, 0, 5);
        formGrid.add(currentPasswordField, 1, 5);

        // New Password
        Label newPasswordLabel = new Label("New Password:");
        newPasswordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Enter new password");
        StyleUtils.styleTextField(newPasswordField);
        formGrid.add(newPasswordLabel, 0, 6);
        formGrid.add(newPasswordField, 1, 6);

        // Confirm Password
        Label confirmPasswordLabel = new Label("Confirm Password:");
        confirmPasswordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm new password");
        StyleUtils.styleTextField(confirmPasswordField);
        formGrid.add(confirmPasswordLabel, 0, 7);
        formGrid.add(confirmPasswordField, 1, 7);

        // Contact Info Section
        Label contactInfoLabel = new Label("Contact Information");
        contactInfoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        contactInfoLabel.setTextFill(Color.web("#2e5339"));
        formGrid.add(contactInfoLabel, 0, 8, 2, 1);

        // Phone Field
        Label phoneLabel = new Label("Phone Number:");
        phoneLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        phoneField = new TextField(customer.getPhone());
        StyleUtils.styleTextField(phoneField);
        formGrid.add(phoneLabel, 0, 9);
        formGrid.add(phoneField, 1, 9);

        // Address Field
        Label addressLabel = new Label("Address:");
        addressLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        addressArea = new TextArea(customer.getAddress() == null ? "" : customer.getAddress());
        addressArea.setWrapText(true);
        addressArea.setPrefRowCount(3);
        addressArea.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 5; -fx-padding: 8;");
        formGrid.add(addressLabel, 0, 10);
        formGrid.add(addressArea, 1, 10);

        // Status Field (Read-only)
        Label statusLabel = new Label("Status:");
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statusDisplay = new Label(customer.getStatus());
        statusDisplay.setFont(Font.font("Arial", 14));
        statusDisplay.setTextFill(customer.getStatus().equals("Active") ? Color.GREEN : Color.RED);
        formGrid.add(statusLabel, 0, 11);
        formGrid.add(statusDisplay, 1, 11);

        // Action Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button saveBtn = StyleUtils.createStyledButton("Save Changes", true);
        saveBtn.setPrefWidth(150);
        saveBtn.setOnAction(e -> saveChanges());

        Button cancelBtn = StyleUtils.createStyledButton("Cancel", false);
        cancelBtn.setPrefWidth(150);
        cancelBtn.setOnAction(e -> resetFields());

        buttonBox.getChildren().addAll(saveBtn, cancelBtn);
        formGrid.add(buttonBox, 0, 12, 2, 1);

        return formGrid;
    }

    private Customer loadCustomerData(String email) {
        Customer customer = new Customer();
        try {
            List<String> customerLines = readAllCustomers();
            for (String line : customerLines) {
                String[] parts = line.split(DELIMITER);
                if (parts.length >= 5 && parts[3].equals(email)) {
                    customer.setFirstName(parts[0]);
                    customer.setLastName(parts[1]);
                    customer.setPhone(parts[2]);
                    customer.setEmail(parts[3]);
                    customer.setPassword(parts[4]);

                    if (parts.length > 5) {
                        String lastPart = parts[parts.length - 1];
                        if (lastPart.equals("Active") || lastPart.equals("Blocked")) {
                            customer.setStatus(lastPart);
                            if (parts.length > 6) {
                                customer.setAddress(parts[5]);
                            }
                        } else {
                            customer.setAddress(parts[5]);
                            customer.setStatus("Active");
                        }
                    } else {
                        customer.setStatus("Active");
                    }
                    break;
                }
            }
        } catch (IOException e) {
            StyleUtils.showAlert("Error", "Failed to load customer data: " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return customer;
    }

    private void saveChanges() {
        String newFirstName = firstNameField.getText();
        String newLastName = lastNameField.getText();
        String newEmail = emailField.getText();
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String newPhone = phoneField.getText();
        String newAddress = addressArea.getText() == null ? "" : addressArea.getText();

        // Validate required fields
        if (newFirstName.isEmpty() || newLastName.isEmpty() || newEmail.isEmpty()) {
            StyleUtils.showAlert("Validation Error", "First Name, Last Name and Email are required fields.", Alert.AlertType.ERROR);
            return;
        }

        // Validate password change if attempted
        if (!newPassword.isEmpty() || !confirmPassword.isEmpty()) {
            if (!newPassword.equals(confirmPassword)) {
                StyleUtils.showAlert("Validation Error", "New password and confirmation don't match.", Alert.AlertType.ERROR);
                return;
            }
            if (newPassword.length() < 8) {
                StyleUtils.showAlert("Validation Error", "Password must be at least 8 characters.", Alert.AlertType.ERROR);
                return;
            }

            // Verify current password if changing password
            Customer customer = loadCustomerData(CustomerSession.getLoggedInCustomerEmail());
            if (!currentPassword.equals(customer.getPassword())) {
                StyleUtils.showAlert("Validation Error", "Current password is incorrect.", Alert.AlertType.ERROR);
                return;
            }
        }

        try {
            List<String> customerLines = readAllCustomers();
            String currentEmail = CustomerSession.getLoggedInCustomerEmail();

            boolean updated = false;
            for (int i = 0; i < customerLines.size(); i++) {
                String line = customerLines.get(i);
                String[] parts = line.split(DELIMITER);

                if (parts.length >= 5 && parts[3].equals(currentEmail)) {
                    StringBuilder updatedLine = new StringBuilder();
                    updatedLine.append(newFirstName).append(DELIMITER);
                    updatedLine.append(newLastName).append(DELIMITER);
                    updatedLine.append(newPhone).append(DELIMITER);
                    updatedLine.append(newEmail).append(DELIMITER);

                    // Use new password if provided, otherwise keep old one
                    String passwordToUse = newPassword.isEmpty() ? parts[4] : newPassword;
                    updatedLine.append(passwordToUse);

                    if (!newAddress.isEmpty()) {
                        updatedLine.append(DELIMITER).append(newAddress);
                    }

                    // Keep the original status
                    if (parts.length > 5 && (parts[parts.length-1].equals("Active") || parts[parts.length-1].equals("Blocked"))) {
                        updatedLine.append(DELIMITER).append(parts[parts.length-1]);
                    } else if (parts.length > 6) {
                        updatedLine.append(DELIMITER).append(parts[parts.length-1]);
                    }

                    customerLines.set(i, updatedLine.toString());
                    updated = true;

                    // Update password in all necessary places
                    if (!newPassword.isEmpty()) {
                        // Update in-memory cache
                        CustomerAuth.updatePassword(currentEmail, newPassword);
                        // Update current session
                        CustomerSession.updatePassword(newPassword);
                    }
                    break;
                }
            }

            if (updated) {
                // Write changes to file
                writeAllCustomers(customerLines);

                // Update UI
                CustomerDashboard.getInstance().updateUserInfo();

                // Clear password fields
                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();

                StyleUtils.showAlert("Success", "Your account information has been updated.", Alert.AlertType.INFORMATION);
            } else {
                StyleUtils.showAlert("Error", "Could not find your account in the system.", Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            StyleUtils.showAlert("Error", "Failed to update account information: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private List<String> readAllCustomers() throws IOException {
        List<String> customerLines = new ArrayList<>();
        File file = new File(CUSTOMERS_FILE);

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

    private void writeAllCustomers(List<String> customerLines) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CUSTOMERS_FILE))) {
            for (String line : customerLines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private void resetFields() {
        String currentEmail = CustomerSession.getLoggedInCustomerEmail();
        Customer customer = loadCustomerData(currentEmail);

        firstNameField.setText(customer.getFirstName());
        lastNameField.setText(customer.getLastName());
        emailField.setText(customer.getEmail());
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        phoneField.setText(customer.getPhone());
        addressArea.setText(customer.getAddress() == null ? "" : customer.getAddress());
        statusDisplay.setText(customer.getStatus());
        statusDisplay.setTextFill(customer.getStatus().equals("Active") ? Color.GREEN : Color.RED);
    }

    private static class Customer {
        private String firstName = "";
        private String lastName = "";
        private String phone = "";
        private String email = "";
        private String password = "";
        private String address = "";
        private String status = "Active";

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}