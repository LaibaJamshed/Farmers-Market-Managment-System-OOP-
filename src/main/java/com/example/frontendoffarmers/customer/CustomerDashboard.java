package com.example.frontendoffarmers.customer;

import com.example.frontendoffarmers.MainApplication;
import com.example.frontendoffarmers.StyleUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import static com.example.frontendoffarmers.StyleUtils.createUserInfoBox;

public class CustomerDashboard {
    private static CustomerDashboard instance;
    private Stage primaryStage;
    private BorderPane root;
    private Button homeBtn;
    private Button ordersBtn;
    private Button cartBtn;
    private Button accountBtn;
    private HBox userInfoBox;

    private CustomerDashboard() {}

    public static CustomerDashboard getInstance() {
        if (instance == null) {
            instance = new CustomerDashboard();
        }
        return instance;
    }

    public void show(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fff8;");

        // Initialize sidebar and content
        createSidebar();
        showHomeContent();

        // Scene Setup
        Scene scene = new Scene(root, 1200, 750);
        scene.getStylesheets().add(getClass().getResource("/com/example/frontendoffarmers/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Farmers Bridge - Customer Dashboard");
        primaryStage.show();
    }

    private void createSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPadding(new Insets(20, 15, 20, 15));
        sidebar.setStyle("-fx-background-color: #e8f5e9;");
        sidebar.setPrefWidth(240);
        sidebar.setSpacing(15);

        // Dashboard Header
        Label dashboardTitle = new Label("Customer Dashboard");
        dashboardTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        dashboardTitle.setTextFill(Color.web("#2e5339"));
        dashboardTitle.setPadding(new Insets(0, 0, 20, 5));

        // User Info Section
        String username = CustomerSession.getLoggedInCustomerName();
        String email = CustomerSession.getLoggedInCustomerEmail();
        userInfoBox = createUserInfoBox(username != null ? username : "Welcome",
                email != null ? email : "customer@example.com");

        // Navigation Buttons
        VBox navButtons = new VBox(8);
        navButtons.setPadding(new Insets(10, 0, 20, 0));

        homeBtn = createSidebarButton("Home", "/com/example/frontendoffarmers/Images/home.jpeg", true);
        ordersBtn = createSidebarButton("My Orders", "/com/example/frontendoffarmers/Images/order.jpeg", false);
        cartBtn = createSidebarButton("My Cart", "/com/example/frontendoffarmers/Images/cart.jpeg", false);
        accountBtn = createSidebarButton("Account", "/com/example/frontendoffarmers/Images/profile.jpeg", false);

        homeBtn.setOnAction(e -> showHomeContent());
        ordersBtn.setOnAction(e -> showOrdersContent());
        cartBtn.setOnAction(e -> showCartContent());
        accountBtn.setOnAction(e -> showAccountContent());

        navButtons.getChildren().addAll(homeBtn, ordersBtn, cartBtn, accountBtn);

        // Logout Button
        Button logoutBtn = StyleUtils.createStyledButton("Logout", false);
        logoutBtn.setGraphic(loadImage("/com/example/frontendoffarmers/Images/logout.jpeg", 20, 20));
        logoutBtn.setPrefWidth(200);
        logoutBtn.setOnAction(e -> {
            CustomerSession.logout();
            Alert alert =new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Logout");
            alert.setHeaderText(null);
            alert.setContentText("You have been logout successfully.");
            StyleUtils.setupAlert(alert);
            alert.showAndWait().ifPresent(response -> {
                // Close the current dashboard window
                Stage stage = (Stage) logoutBtn.getScene().getWindow();
                stage.close();


                new MainApplication().start(new Stage());
            });


        });

        sidebar.getChildren().addAll(dashboardTitle, userInfoBox, navButtons, new Separator(), logoutBtn);
        root.setLeft(sidebar);
    }

    public void showHomeContent() {
        updateActiveButton(homeBtn);

        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(25));
        contentBox.setStyle("-fx-background-color: #f8fff8;");

        Label welcomeLabel = StyleUtils.createTitleLabel("Browse Products");

        TilePane categoriesPane = new TilePane();
        categoriesPane.setPadding(new Insets(10));
        categoriesPane.setHgap(25);
        categoriesPane.setVgap(25);
        categoriesPane.setPrefColumns(3);

        categoriesPane.getChildren().addAll(
                createCategoryCard("Fruits & Vegetables", "/com/example/frontendoffarmers/Images/vegetables.jpeg"),
                createCategoryCard("Dairy Products", "/com/example/frontendoffarmers/Images/dairy.jpg"),
                createCategoryCard("Canned Goods", "/com/example/frontendoffarmers/Images/canned.jpg"),
                createCategoryCard("Spices", "/com/example/frontendoffarmers/Images/spice.jpeg"),
                createCategoryCard("Frozen Items", "/com/example/frontendoffarmers/Images/frozen.jpeg")
        );

        contentBox.getChildren().addAll(welcomeLabel, categoriesPane);

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fff8; -fx-border-color: transparent;");
        root.setCenter(scrollPane);
    }

    public void showAccountContent() {
        updateActiveButton(accountBtn);
        new AccountView().show(root);
    }

    public void showOrdersContent() {
        updateActiveButton(ordersBtn);
        new CustomerOrderManager().show(root);
    }

    public void showCartContent() {
        updateActiveButton(cartBtn);
        new CartView().show(root);
    }

    public void showProductsForCategory(String categoryName) {
        updateActiveButton(homeBtn);
        new ProductView().show(root, categoryName);
    }

    private void updateActiveButton(Button activeButton) {
        homeBtn.setStyle(getButtonStyle(false));
        ordersBtn.setStyle(getButtonStyle(false));
        cartBtn.setStyle(getButtonStyle(false));
        accountBtn.setStyle(getButtonStyle(false));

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

    private VBox createCategoryCard(String categoryName, String imagePath) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 8, 0, 0, 2);");

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #f0fff7; -fx-border-color: #c8e6c9; " +
                "-fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 10, 0, 0, 3);"));

        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 8, 0, 0, 2);"));

        card.setOnMouseClicked(e -> showProductsForCategory(categoryName));

        ImageView imageView = loadImage(imagePath, 160, 160);
        imageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");
        card.getChildren().add(imageView);

        Label nameLabel = new Label(categoryName);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2e5339;");
        card.getChildren().add(nameLabel);

        return card;
    }

    private Button createSidebarButton(String text, String iconPath, boolean isActive) {
        ImageView icon = loadImage(iconPath, 24, 24);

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

    private ImageView loadImage(String path, double width, double height) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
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

    public void updateUserInfo() {
        String username = CustomerSession.getLoggedInCustomerName();
        String email = CustomerSession.getLoggedInCustomerEmail();
        userInfoBox.getChildren().clear();
        userInfoBox.getChildren().addAll(
                loadImage("/com/example/frontendoffarmers/Images/profile.jpeg", 50, 50),
                createUserInfoVBox(username != null ? username : "Welcome",
                        email != null ? email : "customer@example.com")
        );
    }

    private VBox createUserInfoVBox(String username, String email) {
        VBox userText = new VBox(2);
        Label userName = new Label(username);
        userName.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        userName.setTextFill(Color.web("#2e5339"));
        Label userEmail = new Label(email);
        userEmail.setFont(Font.font("Arial", 12));
        userEmail.setTextFill(Color.web("#5a7d5a"));
        userText.getChildren().addAll(userName, userEmail);
        return userText;
    }
}