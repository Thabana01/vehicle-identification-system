package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.CustomerDAO;
import com.example.vehicleidentificationsystem.model.Customer;
import com.example.vehicleidentificationsystem.util.AlertUtil;
import com.example.vehicleidentificationsystem.util.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class CustomerController implements Initializable {

    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, String> custNameCol;
    @FXML private TableColumn<Customer, String> custEmailCol;
    @FXML private TableColumn<Customer, String> custPhoneCol;
    @FXML private TableColumn<Customer, String> custAddressCol;
    @FXML private TableColumn<Customer, String> licenseCol;
    @FXML private TextField searchField;

    private CustomerDAO customerDAO;
    private ObservableList<Customer> customerList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            customerDAO = new CustomerDAO();
            setupTableColumns();
            loadCustomers();
            System.out.println("CustomerController initialized");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Initialization Error", "Failed to initialize customer module: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        custNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        custEmailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        custPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        custAddressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        licenseCol.setCellValueFactory(new PropertyValueFactory<>("licenseNumber"));
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            System.out.println("Loading " + customers.size() + " customers");
            customerList = FXCollections.observableArrayList(customers);
            customerTable.setItems(customerList);
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Database Error", "Failed to load customers: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddCustomer() {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("Add New Customer");
        dialog.setHeaderText("Enter Customer Information");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        // Create fields with error labels
        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        Label nameError = new Label();
        nameError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        nameError.setVisible(false);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        Label emailError = new Label();
        emailError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        emailError.setVisible(false);

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        Label phoneError = new Label();
        phoneError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        phoneError.setVisible(false);

        TextField addressField = new TextField();
        addressField.setPromptText("Address");

        TextField licenseField = new TextField();
        licenseField.setPromptText("License Number");
        Label licenseError = new Label();
        licenseError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        licenseError.setVisible(false);

        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");
        Label dobError = new Label();
        dobError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        dobError.setVisible(false);

        // ==================== FIX: NAME FIELD - BLOCK NUMBERS ====================
        nameField.textProperty().addListener((obs, old, val) -> {
            // Block numbers (0-9) and special characters - only allow letters, spaces, hyphens, apostrophes
            if (!val.matches("[A-Za-z\\s\\-']*")) {
                nameField.setText(old);
                return;
            }

            // Check length
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(nameField, nameError, "Name is required");
            } else if (val.trim().length() < 2) {
                ValidationUtils.showFieldError(nameField, nameError, "Name must be at least 2 characters");
            } else if (val.trim().length() > 50) {
                ValidationUtils.showFieldError(nameField, nameError, "Name cannot exceed 50 characters");
            } else if (!ValidationUtils.isValidName(val)) {
                ValidationUtils.showFieldError(nameField, nameError, "Name must contain only letters, spaces, hyphens, and apostrophes");
            } else {
                ValidationUtils.clearFieldError(nameField, nameError);
            }
            validateForm(nameField, emailField, phoneField, licenseField, dobPicker, (Button) dialog.getDialogPane().lookupButton(saveButtonType));
        });

        // ==================== FIX: PHONE FIELD - NUMBERS ONLY ====================
        phoneField.textProperty().addListener((obs, old, val) -> {
            // Allow only numbers (digits 0-9)
            if (!val.matches("\\d*")) {
                phoneField.setText(old);
                return;
            }
            // Limit to 8 digits
            if (val.length() > 8) {
                phoneField.setText(old);
                return;
            }

            if (val.length() > 0 && !ValidationUtils.isValidPhone(val)) {
                ValidationUtils.showFieldError(phoneField, phoneError, "Phone must be 8 digits starting with 6,8,9");
            } else {
                ValidationUtils.clearFieldError(phoneField, phoneError);
            }
            validateForm(nameField, emailField, phoneField, licenseField, dobPicker, (Button) dialog.getDialogPane().lookupButton(saveButtonType));
        });

        // ==================== FIX: EMAIL FIELD ====================
        emailField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidEmail(val)) {
                ValidationUtils.showFieldError(emailField, emailError, "Enter valid email (e.g., name@domain.com)");
            } else {
                ValidationUtils.clearFieldError(emailField, emailError);
            }
            validateForm(nameField, emailField, phoneField, licenseField, dobPicker, (Button) dialog.getDialogPane().lookupButton(saveButtonType));
        });

        // ==================== FIX: LICENSE FIELD - ALPHANUMERIC ONLY ====================
        licenseField.textProperty().addListener((obs, old, val) -> {
            // Allow only alphanumeric and convert to uppercase
            String filtered = val.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
            if (!filtered.equals(val)) {
                licenseField.setText(filtered);
                return;
            }

            if (!ValidationUtils.isValidLicenseNumber(filtered)) {
                ValidationUtils.showFieldError(licenseField, licenseError, "License number: 5-15 alphanumeric characters");
            } else {
                ValidationUtils.clearFieldError(licenseField, licenseError);
            }
            validateForm(nameField, emailField, phoneField, licenseField, dobPicker, (Button) dialog.getDialogPane().lookupButton(saveButtonType));
        });

        // ==================== FIX: DATE OF BIRTH ====================
        dobPicker.valueProperty().addListener((obs, old, val) -> {
            if (val != null && val.isAfter(LocalDate.now())) {
                ValidationUtils.showFieldError(dobPicker, dobError, "Date cannot be in the future");
            } else if (val != null && LocalDate.now().getYear() - val.getYear() < 18) {
                ValidationUtils.showFieldError(dobPicker, dobError, "Customer must be at least 18 years old");
            } else {
                ValidationUtils.clearFieldError(dobPicker, dobError);
            }
            validateForm(nameField, emailField, phoneField, licenseField, dobPicker, (Button) dialog.getDialogPane().lookupButton(saveButtonType));
        });

        // Layout
        grid.add(new Label("Name:*"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(nameError, 2, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(emailError, 2, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(phoneError, 2, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(addressField, 1, 3);
        grid.add(new Label("License Number:*"), 0, 4);
        grid.add(licenseField, 1, 4);
        grid.add(licenseError, 2, 4);
        grid.add(new Label("Date of Birth:"), 0, 5);
        grid.add(dobPicker, 1, 5);
        grid.add(dobError, 2, 5);

        dialog.getDialogPane().setContent(grid);

        final Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Customer customer = new Customer(
                        0,
                        nameField.getText().trim(),
                        addressField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim(),
                        licenseField.getText().trim().toUpperCase(),
                        dobPicker.getValue()
                );
                System.out.println("Creating customer: " + customer.getName());
                return customer;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(customer -> {
            try {
                customerDAO.addCustomer(customer);
                loadCustomers();
                AlertUtil.showInfo("Success", "Customer added successfully!");
            } catch (SQLException e) {
                e.printStackTrace();
                AlertUtil.showError("Error", "Failed to add customer: " + e.getMessage());
            }
        });
    }

    private void validateForm(TextField nameField, TextField emailField, TextField phoneField,
                              TextField licenseField, DatePicker dobPicker, Button saveButton) {
        boolean isValid = ValidationUtils.isValidName(nameField.getText()) &&
                (emailField.getText().isEmpty() || ValidationUtils.isValidEmail(emailField.getText())) &&
                (phoneField.getText().isEmpty() || ValidationUtils.isValidPhone(phoneField.getText())) &&
                ValidationUtils.isValidLicenseNumber(licenseField.getText()) &&
                dobPicker.getValue() != null &&
                !dobPicker.getValue().isAfter(LocalDate.now()) &&
                LocalDate.now().getYear() - dobPicker.getValue().getYear() >= 18;

        saveButton.setDisable(!isValid);
    }

    @FXML
    private void handleEditCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a customer to edit");
            return;
        }

        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle("Edit Customer");
        dialog.setHeaderText("Edit Customer Information");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        TextField nameField = new TextField(selected.getName());
        Label nameError = new Label();
        nameError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        nameError.setVisible(false);

        TextField emailField = new TextField(selected.getEmail());
        Label emailError = new Label();
        emailError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        emailError.setVisible(false);

        TextField phoneField = new TextField(selected.getPhone());
        Label phoneError = new Label();
        phoneError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        phoneError.setVisible(false);

        TextField addressField = new TextField(selected.getAddress());

        TextField licenseField = new TextField(selected.getLicenseNumber());
        Label licenseError = new Label();
        licenseError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        licenseError.setVisible(false);

        DatePicker dobPicker = new DatePicker(selected.getDateOfBirth());
        Label dobError = new Label();
        dobError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        dobError.setVisible(false);

        // Real-time validation with restrictions
        nameField.textProperty().addListener((obs, old, val) -> {
            if (!val.matches("[A-Za-z\\s\\-']*")) {
                nameField.setText(old);
                return;
            }
            if (!ValidationUtils.isValidName(val)) {
                ValidationUtils.showFieldError(nameField, nameError, "Name must be 2-50 letters only");
            } else {
                ValidationUtils.clearFieldError(nameField, nameError);
            }
        });

        emailField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidEmail(val)) {
                ValidationUtils.showFieldError(emailField, emailError, "Enter valid email");
            } else {
                ValidationUtils.clearFieldError(emailField, emailError);
            }
        });

        phoneField.textProperty().addListener((obs, old, val) -> {
            if (!val.matches("\\d*")) {
                phoneField.setText(old);
                return;
            }
            if (val.length() > 8) {
                phoneField.setText(old);
                return;
            }
            if (val.length() > 0 && !ValidationUtils.isValidPhone(val)) {
                ValidationUtils.showFieldError(phoneField, phoneError, "Phone must be 8 digits starting with 6,8,9");
            } else {
                ValidationUtils.clearFieldError(phoneField, phoneError);
            }
        });

        licenseField.textProperty().addListener((obs, old, val) -> {
            String filtered = val.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
            if (!filtered.equals(val)) {
                licenseField.setText(filtered);
                return;
            }
            if (!ValidationUtils.isValidLicenseNumber(filtered)) {
                ValidationUtils.showFieldError(licenseField, licenseError, "License number: 5-15 alphanumeric");
            } else {
                ValidationUtils.clearFieldError(licenseField, licenseError);
            }
        });

        dobPicker.valueProperty().addListener((obs, old, val) -> {
            if (val != null && val.isAfter(LocalDate.now())) {
                ValidationUtils.showFieldError(dobPicker, dobError, "Date cannot be in the future");
            } else {
                ValidationUtils.clearFieldError(dobPicker, dobError);
            }
        });

        grid.add(new Label("Name:*"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(nameError, 2, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(emailError, 2, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(phoneError, 2, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(addressField, 1, 3);
        grid.add(new Label("License Number:*"), 0, 4);
        grid.add(licenseField, 1, 4);
        grid.add(licenseError, 2, 4);
        grid.add(new Label("Date of Birth:"), 0, 5);
        grid.add(dobPicker, 1, 5);
        grid.add(dobError, 2, 5);

        dialog.getDialogPane().setContent(grid);

        final Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(false);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new Customer(
                        selected.getId(),
                        nameField.getText().trim(),
                        addressField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim(),
                        licenseField.getText().trim().toUpperCase(),
                        dobPicker.getValue()
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(customer -> {
            try {
                customerDAO.updateCustomer(customer);
                loadCustomers();
                AlertUtil.showInfo("Success", "Customer updated successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to update customer: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleDeleteCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a customer to delete");
            return;
        }

        if (AlertUtil.showConfirmation("Confirm Delete", "Delete customer " + selected.getName() + "?")) {
            try {
                customerDAO.deleteCustomer(selected.getId());
                loadCustomers();
                AlertUtil.showInfo("Success", "Customer deleted successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete customer: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleViewVehicles() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a customer to view vehicles");
            return;
        }
        AlertUtil.showInfo("Customer Vehicles", "Vehicles owned by " + selected.getName());
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadCustomers();
            return;
        }
        try {
            List<Customer> results = customerDAO.searchCustomers(searchTerm);
            customerList = FXCollections.observableArrayList(results);
            customerTable.setItems(customerList);
        } catch (SQLException e) {
            AlertUtil.showError("Search Error", "Failed to search customers: " + e.getMessage());
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadCustomers();
    }

    @FXML
    private void handleRefresh() {
        loadCustomers();
        AlertUtil.showInfo("Refreshed", "Customer list has been refreshed");
    }
}