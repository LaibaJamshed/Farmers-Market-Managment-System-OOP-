package com.example.frontendoffarmers.admin;

import com.example.frontendoffarmers.StyleUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminCustomerManager {
    private static final String CUSTOMER_FILE = "customers.txt";
    private TableView<Customer> customerTable;
    private ObservableList<Customer> customerData;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void show(BorderPane root) {
        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(20));
        contentBox.setStyle("-fx-background-color: #f8fff8;");

        // Title and header
        Label titleLabel = new Label("Customer Account Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web("#2e5339"));

        Label subtitleLabel = new Label("View and manage all registered customers");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.web("#6c757d"));

        // Search and filter controls
        HBox searchBox = new HBox(15);
        searchBox.setPadding(new Insets(15, 0, 15, 0));

        TextField searchField = new TextField();
        searchField.setPromptText("Search customers...");
        searchField.setPrefWidth(300);

        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("All Customers", "Active", "Blocked");
        filterCombo.setValue("All Customers");

        Button searchBtn = StyleUtils.createStyledButton("Search", true);
        Button refreshBtn = StyleUtils.createStyledButton("Refresh", false);
        refreshBtn.setGraphic(StyleUtils.loadImage("/com/example/frontendoffarmers/Images/refresh.jpeg", 16, 16));

        searchBox.getChildren().addAll(searchField, filterCombo, searchBtn, refreshBtn);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        // Customer table
        setupCustomerTable();

        // Action buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setPadding(new Insets(15, 0, 0, 0));

        Button viewDetailsBtn = StyleUtils.createStyledButton("View Details", false);
        Button blockBtn = StyleUtils.createStyledButton("Block", false);
        Button unblockBtn = StyleUtils.createStyledButton("Unblock", false);
        Button exportBtn = StyleUtils.createStyledButton("Export Data", false);

        buttonBox.getChildren().addAll(viewDetailsBtn, blockBtn, unblockBtn, exportBtn);

        // Set up event handlers
        refreshBtn.setOnAction(e -> refreshCustomerData());
        searchBtn.setOnAction(e -> searchCustomers(searchField.getText(), filterCombo.getValue()));
        viewDetailsBtn.setOnAction(e -> showCustomerDetails());
        blockBtn.setOnAction(e -> toggleCustomerStatus(false));
        unblockBtn.setOnAction(e -> toggleCustomerStatus(true));
        exportBtn.setOnAction(e -> exportCustomerData());

        // Load initial data
        refreshCustomerData();

        contentBox.getChildren().addAll(titleLabel, subtitleLabel, searchBox, customerTable, buttonBox);
        root.setCenter(contentBox);
    }

    private TableColumn<Customer, String> createStyledColumn(String title, String property) {
        TableColumn<Customer, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));

        // Column header styling
        column.setStyle("-fx-font-family: 'Arial'; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: bold; " +
                "-fx-text-fill: #2e5339; " +
                "-fx-alignment: CENTER-LEFT;");

        // Cell styling
        column.setCellFactory(tc -> new TableCell<Customer, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-family: 'Arial'; -fx-font-size: 13px;");
                }
            }
        });

        return column;
    }

    private void setupCustomerTable() {
        customerTable = new TableView<>();
        customerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        customerTable.setStyle("-fx-background-color: white; " +
                "-fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0); " +
                "-fx-padding: 0 0 5 0;");

        // Alternate row coloring
        customerTable.setRowFactory(tv -> new TableRow<Customer>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null && !empty) {
                    if (getIndex() % 2 == 0) {
                        setStyle("-fx-background-color: white;");
                    } else {
                        setStyle("-fx-background-color: #f8f8f8;");
                    }

                    // Highlight blocked customers
                    if ("Blocked".equals(item.getStatus())) {
                        setStyle(getStyle() + " -fx-text-fill: #b71c1c;");
                    }
                }
            }
        });

        // Columns with modern styling
        TableColumn<Customer, String> firstNameCol = createStyledColumn("First Name", "firstName");
        TableColumn<Customer, String> lastNameCol = createStyledColumn("Last Name", "lastName");
        TableColumn<Customer, String> emailCol = createStyledColumn("Email", "email");
        TableColumn<Customer, String> phoneCol = createStyledColumn("Phone", "phone");
        TableColumn<Customer, String> joinDateCol = createStyledColumn("Join Date", "joinDate");
        TableColumn<Customer, String> statusCol = createStyledColumn("Status", "status");

        // Custom cell factory for status column to add colored badges
        statusCol.setCellFactory(column -> new TableCell<Customer, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setAlignment(Pos.CENTER);

                    // Style as a badge
                    if ("Active".equals(item)) {
                        setStyle("-fx-background-color: #e8f5e9; " +
                                "-fx-text-fill: #2e7d32; " +
                                "-fx-font-weight: bold; " +
                                "-fx-padding: 3 8; " +
                                "-fx-background-radius: 10; " +
                                "-fx-border-radius: 10;");
                    } else {
                        setStyle("-fx-background-color: #ffebee; " +
                                "-fx-text-fill: #c62828; " +
                                "-fx-font-weight: bold; " +
                                "-fx-padding: 3 8; " +
                                "-fx-background-radius: 10; " +
                                "-fx-border-radius: 10;");
                    }
                }
            }
        });

        customerTable.getColumns().addAll(firstNameCol, lastNameCol, emailCol, phoneCol, joinDateCol, statusCol);

        // Add hover effect to rows
        customerTable.setRowFactory(tv -> {
            TableRow<Customer> row = new TableRow<>();
            row.hoverProperty().addListener((obs) -> {
                if (row.isHover() && !row.isEmpty()) {
                    row.setStyle("-fx-background-color: #e8f5e9;");
                } else {
                    if (row.getIndex() % 2 == 0) {
                        row.setStyle("-fx-background-color: white;");
                    } else {
                        row.setStyle("-fx-background-color: #f8f8f8;");
                    }
                }
            });
            return row;
        });
    }

    private void refreshCustomerData() {
        List<Customer> customers = loadCustomersFromFile();
        customerData = FXCollections.observableArrayList(customers);
        customerTable.setItems(customerData);
    }

    private List<Customer> loadCustomersFromFile() {
        List<Customer> customers = new ArrayList<>();
        File customerFile = new File(CUSTOMER_FILE);

        if (!customerFile.exists()) {
            return customers;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(customerFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split("::");
                if (parts.length >= 5) {
                    // Format: first::last::phone::email::password
                    String firstName = parts[0];
                    String lastName = parts[1];
                    String phone = parts[2];
                    String email = parts[3];

                    // Default status is "Active" for existing customers
                    String status = parts.length > 5 ? parts[parts.length - 1] : "Active";

                    // Use current date as join date if not specified
                    String joinDate = parts.length > 6 ? parts[parts.length - 2] : LocalDate.now().format(dateFormatter);

                    customers.add(new Customer(
                            firstName, lastName, email, phone,
                            joinDate, status
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return customers;
    }

    private void searchCustomers(String query, String filter) {
        List<Customer> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (Customer customer : customerData) {
            boolean matchesSearch = query.isEmpty() ||
                    customer.getFirstName().toLowerCase().contains(lowerQuery) ||
                    customer.getLastName().toLowerCase().contains(lowerQuery) ||
                    customer.getEmail().toLowerCase().contains(lowerQuery) ||
                    customer.getPhone().contains(query);

            boolean matchesFilter = filter.equals("All Customers") ||
                    (filter.equals("Active") && customer.getStatus().equalsIgnoreCase("Active")) ||
                    (filter.equals("Blocked") && customer.getStatus().equalsIgnoreCase("Blocked"));

            if (matchesSearch && matchesFilter) {
                filtered.add(customer);
            }
        }

        customerTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void showCustomerDetails() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            StyleUtils.showAlert("No Selection", "Please select a customer first.", Alert.AlertType.WARNING);
            return;
        }

        // Create a detailed view dialog
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Customer Details");
        dialog.setHeaderText("Detailed Information for " + selected.getFirstName() + " " + selected.getLastName());

        // Create content
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Add customer details
        grid.addRow(0, new Label("First Name:"), new Label(selected.getFirstName()));
        grid.addRow(1, new Label("Last Name:"), new Label(selected.getLastName()));
        grid.addRow(2, new Label("Email:"), new Label(selected.getEmail()));
        grid.addRow(3, new Label("Phone:"), new Label(selected.getPhone()));
        grid.addRow(4, new Label("Join Date:"), new Label(selected.getJoinDate()));
        grid.addRow(5, new Label("Status:"), new Label(selected.getStatus()));

        // Add order history section (would be populated from actual data)
        grid.addRow(6, new Label("Order History:"), new Label("View order history in Orders Manager"));

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }

    private void toggleCustomerStatus(boolean activate) {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            StyleUtils.showAlert("No Selection", "Please select a customer first.", Alert.AlertType.WARNING);
            return;
        }

        String newStatus = activate ? "Active" : "Blocked";
        String action = activate ? "unblock" : "block";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Status Change");
        confirm.setHeaderText("Change customer status");
        confirm.setContentText("Are you sure you want to " + action + " " +
                selected.getFirstName() + " " + selected.getLastName() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Update the status in memory
            selected.setStatus(newStatus);

            // Update the status in the file
            updateCustomerStatusInFile(selected.getEmail(), newStatus);

            // Refresh the table
            customerTable.refresh();

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Status Updated");
            success.setHeaderText(null);
            success.setContentText("Customer status has been updated to " + newStatus);
            success.showAndWait();
        }
    }

    private void updateCustomerStatusInFile(String email, String newStatus) {
        try {
            File inputFile = new File(CUSTOMER_FILE);
            File tempFile = new File("temp_customers.txt");

            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("::");
                if (parts.length >= 5 && parts[3].equals(email)) {
                    // Reconstruct the line properly
                    StringBuilder updatedLine = new StringBuilder();

                    // First 5 fields are always present (first, last, phone, email, password)
                    updatedLine.append(parts[0])  // first name
                            .append("::").append(parts[1])  // last name
                            .append("::").append(parts[2])  // phone
                            .append("::").append(parts[3])  // email
                            .append("::").append(parts[4]); // password

                    // Add address if present (6th field)
                    if (parts.length > 5 && !parts[5].equals("Active") && !parts[5].equals("Blocked")) {
                        updatedLine.append("::").append(parts[5]);
                    }

                    // Add the new status
                    updatedLine.append("::").append(newStatus);

                    writer.write(updatedLine.toString());
                } else {
                    writer.write(line);
                }
                writer.newLine();
            }

            writer.close();
            reader.close();

            // Replace the original file with the temp file
            if (inputFile.delete()) {
                if (!tempFile.renameTo(inputFile)) {
                    throw new IOException("Failed to rename temp file");
                }
            } else {
                throw new IOException("Failed to delete original file");
            }
        } catch (IOException e) {
            e.printStackTrace();
            StyleUtils.showAlert("Error", "Failed to update customer status in file: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void exportCustomerData() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Customer Data");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("customers_export_" + LocalDate.now() + ".csv");

        File file = fileChooser.showSaveDialog(customerTable.getScene().getWindow());

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                // Write CSV header
                writer.write("First Name,Last Name,Email,Phone,Join Date,Status");
                writer.newLine();

                // Write each customer's data
                for (Customer customer : customerTable.getItems()) {
                    writer.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                            customer.getFirstName(),
                            customer.getLastName(),
                            customer.getEmail(),
                            customer.getPhone(),
                            customer.getJoinDate(),
                            customer.getStatus()));
                    writer.newLine();
                }

                StyleUtils.showAlert("Export Successful",
                        "Customer data exported to:\n" + file.getAbsolutePath(),
                        Alert.AlertType.INFORMATION);
            } catch (IOException ex) {
                StyleUtils.showAlert("Export Failed",
                        "Error saving file:\n" + ex.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    public static class Customer {
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String joinDate;
        private String status;

        public Customer(String firstName, String lastName, String email, String phone,
                        String joinDate, String status) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
            this.phone = phone;
            this.joinDate = joinDate;
            this.status = status;
        }

        // Getters and setters
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getJoinDate() { return joinDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}