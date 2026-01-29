package com.example.frontendoffarmers.customer;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class CustomerAuth {
    private static final String FILE_PATH = "customers.txt";
    private static final Map<String, String> passwordMap = new HashMap<>();
    private static final Map<String, Customer> customerMap = new HashMap<>();

    static {
        loadCustomers();
    }

    private static void loadCustomers() {
        passwordMap.clear();
        customerMap.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("::")) {
                    String[] parts = line.split("::");
                    if (parts.length >= 5) {
                        String email = parts[3];
                        String password = parts[4];

                        Customer customer = new Customer();
                        customer.setFirstName(parts[0]);
                        customer.setLastName(parts[1]);
                        customer.setPhone(parts[2]);
                        customer.setEmail(email);
                        customer.setPassword(password);

                        if (parts.length > 5) {
                            if (!parts[5].equals("Active") && !parts[5].equals("Blocked")) {
                                customer.setAddress(parts[5]);
                                if (parts.length > 6) {
                                    customer.setStatus(parts[6]);
                                }
                            } else {
                                customer.setStatus(parts[5]);
                            }
                        }

                        passwordMap.put(email, password);
                        customerMap.put(email, customer);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
    }

    public static boolean login(String email, String password) {
        // First check if we have a matching session
        if (CustomerSession.isLoggedIn() &&
                CustomerSession.getLoggedInCustomerEmail().equals(email) &&
                CustomerSession.getLoggedInCustomerPassword().equals(password)) {
            return true;
        }

        // Then check the password map
        if (passwordMap.containsKey(email) && passwordMap.get(email).equals(password)) {
            Customer customer = customerMap.get(email);
            CustomerSession.login(
                    email,
                    customer.getFirstName() + " " + customer.getLastName(),
                    email,
                    customer.getPhone(),
                    customer.getAddress(),
                    password,
                    customer.getStatus()
            );
            return true;
        }

        return false;
    }

    public static synchronized void updatePassword(String email, String newPassword) {
        passwordMap.put(email, newPassword);
        if (customerMap.containsKey(email)) {
            customerMap.get(email).setPassword(newPassword);
        }
        updateCustomerFile(email, newPassword);
    }

    private static void updateCustomerFile(String email, String newPassword) {
        try {
            File inputFile = new File(FILE_PATH);
            File tempFile = new File("temp_customers.txt");

            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("::")) {
                    String[] parts = line.split("::");
                    if (parts.length >= 5 && parts[3].equals(email)) {
                        // Rebuild the line with new password
                        StringBuilder newLine = new StringBuilder();
                        newLine.append(parts[0]).append("::")
                                .append(parts[1]).append("::")
                                .append(parts[2]).append("::")
                                .append(parts[3]).append("::")
                                .append(newPassword);

                        // Add address if exists
                        if (parts.length > 5 && !parts[5].equals("Active") && !parts[5].equals("Blocked")) {
                            newLine.append("::").append(parts[5]);
                            if (parts.length > 6) {
                                newLine.append("::").append(parts[6]);
                            }
                        } else if (parts.length > 5) {
                            newLine.append("::").append(parts[5]);
                        }

                        line = newLine.toString();
                    }
                }
                writer.write(line);
                writer.newLine();
            }

            writer.close();
            reader.close();

            // Replace the original file
            if (inputFile.delete()) {
                tempFile.renameTo(inputFile);
            }
        } catch (IOException e) {
            System.out.println("Error updating password: " + e.getMessage());
        }
    }

    public static class Customer {
        private String firstName;
        private String lastName;
        private String phone;
        private String email;
        private String password;
        private String address;
        private String status = "Active";

        // Getters and setters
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