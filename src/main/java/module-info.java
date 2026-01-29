module com.example.frontendoffarmers {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;


    opens com.example.frontendoffarmers to javafx.fxml;
    exports com.example.frontendoffarmers;
    exports com.example.frontendoffarmers.admin;
    opens com.example.frontendoffarmers.admin to javafx.fxml;
    exports com.example.frontendoffarmers.customer;
    opens com.example.frontendoffarmers.customer to javafx.fxml;
}