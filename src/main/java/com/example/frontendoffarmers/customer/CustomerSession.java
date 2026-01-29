package com.example.frontendoffarmers.customer;

public class CustomerSession {
    private static String loggedInCustomerId;
    private static String loggedInCustomerName;
    private static String loggedInCustomerEmail;
    private static String loggedInCustomerPhone;
    private static String loggedInCustomerAddress;
    private static String loggedInCustomerPassword;
    private static String loggedInCustomerStatus;

    public static void login(String customerId, String name, String email,
                             String phone, String address, String password, String status) {
        loggedInCustomerId = customerId;
        loggedInCustomerName = name;
        loggedInCustomerEmail = email;
        loggedInCustomerPhone = phone;
        loggedInCustomerAddress = address;
        loggedInCustomerPassword = password;
        loggedInCustomerStatus = status;
    }

    public static void logout() {
        loggedInCustomerId = null;
        loggedInCustomerName = null;
        loggedInCustomerEmail = null;
        loggedInCustomerPhone = null;
        loggedInCustomerAddress = null;
        loggedInCustomerPassword = null;
        loggedInCustomerStatus = null;
    }

    public static String getLoggedInCustomer() {
        return loggedInCustomerId;
    }

    public static String getLoggedInCustomerName() {
        return loggedInCustomerName;
    }

    public static String getLoggedInCustomerEmail() {
        return loggedInCustomerEmail;
    }

    public static String getLoggedInCustomerPhone() {
        return loggedInCustomerPhone;
    }

    public static String getLoggedInCustomerAddress() {
        return loggedInCustomerAddress;
    }

    public static String getLoggedInCustomerPassword() {
        return loggedInCustomerPassword;
    }

    public static String getLoggedInCustomerStatus() {
        return loggedInCustomerStatus;
    }

    public static void updatePassword(String newPassword) {
        loggedInCustomerPassword = newPassword;
    }

    public static boolean isLoggedIn() {
        return loggedInCustomerId != null;
    }

    public static boolean isAccountActive() {
        return "Active".equals(loggedInCustomerStatus);
    }
}