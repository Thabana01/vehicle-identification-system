package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.*;
import com.example.vehicleidentificationsystem.model.*;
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

public class CustomerQueryController implements Initializable {

    // Submit Query Tab
    @FXML private ComboBox<String> vehicleCombo;
    @FXML private TextField customerNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextArea queryArea;

    // Error Labels for Submit Query
    @FXML private Label vehicleError;
    @FXML private Label nameError;
    @FXML private Label emailError;
    @FXML private Label phoneError;
    @FXML private Label queryError;

    // My Queries Tab
    @FXML private TableView<CustomerQuery> queryTable;
    @FXML private TableColumn<CustomerQuery, String> dateCol;
    @FXML private TableColumn<CustomerQuery, String> vehicleCol;
    @FXML private TableColumn<CustomerQuery, String> queryCol;
    @FXML private TableColumn<CustomerQuery, String> responseCol;
    @FXML private TableColumn<CustomerQuery, String> statusCol;
    @FXML private TextField searchField;

    // Admin Manage Queries Tab
    @FXML private TableView<CustomerQuery> pendingTable;
    @FXML private TableColumn<CustomerQuery, String> pendingDateCol;
    @FXML private TableColumn<CustomerQuery, String> customerCol;
    @FXML private TableColumn<CustomerQuery, String> pendingVehicleCol;
    @FXML private TableColumn<CustomerQuery, String> pendingQueryCol;
    @FXML private TableColumn<CustomerQuery, String> pendingStatusCol;
    @FXML private TextArea selectedQueryArea;
    @FXML private TextArea responseArea;

    // Response error label
    @FXML private Label responseError;

    // Action Buttons
    @FXML private Button deleteMyQueryButton;
    @FXML private Button deletePendingButton;
    @FXML private Button submitButton;
    @FXML private Button respondButton;
    @FXML private Button editQueryButton;
    @FXML private Button reopenQueryButton;
    @FXML private Button deleteOldQueriesButton;

    private CustomerQueryDAO customerQueryDAO;
    private VehicleDAO vehicleDAO;
    private CustomerDAO customerDAO;
    private ObservableList<CustomerQuery> queryList;
    private ObservableList<CustomerQuery> pendingList;
    private CustomerQuery selectedQuery;
    private CustomerQuery selectedMyQuery;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            customerQueryDAO = new CustomerQueryDAO();
            vehicleDAO = new VehicleDAO();
            customerDAO = new CustomerDAO();

            setupTables();
            loadVehicles();
            loadQueries();
            loadPendingQueries();
            setupValidation();
            setupSubmitButtonValidation();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Initialization Error", "Failed to initialize: " + e.getMessage());
        }
    }

    private void setupTables() {
        // My Queries Table
        dateCol.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        vehicleCol.setCellValueFactory(new PropertyValueFactory<>("vehicleRegNumber"));
        queryCol.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        responseCol.setCellValueFactory(new PropertyValueFactory<>("responseText"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        queryTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                selectedMyQuery = newVal;
            }
        });

        // Pending Table (Admin)
        pendingDateCol.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        pendingVehicleCol.setCellValueFactory(new PropertyValueFactory<>("vehicleRegNumber"));
        pendingQueryCol.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        pendingStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        pendingTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                selectedQuery = newVal;
                selectedQueryArea.setText(newVal.getQueryText());
                responseArea.clear();
                if (responseError != null) responseError.setVisible(false);
            }
        });
    }

    private void setupValidation() {
        // Name validation
        customerNameField.textProperty().addListener((obs, old, val) -> {
            if (!ValidationUtils.isValidName(val)) {
                ValidationUtils.showFieldError(customerNameField, nameError, "Name must be 2-50 letters only");
            } else {
                ValidationUtils.clearFieldError(customerNameField, nameError);
            }
        });

        // Email validation
        emailField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidEmail(val)) {
                ValidationUtils.showFieldError(emailField, emailError, "Enter valid email (e.g., name@domain.com)");
            } else {
                ValidationUtils.clearFieldError(emailField, emailError);
            }
        });

        // Phone validation
        phoneField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidPhone(val)) {
                ValidationUtils.showFieldError(phoneField, phoneError, "Phone must be 8 digits starting with 6,8,9");
            } else {
                ValidationUtils.clearFieldError(phoneField, phoneError);
            }
        });

        // Vehicle selection validation
        vehicleCombo.valueProperty().addListener((obs, old, val) -> {
            if (val == null) {
                ValidationUtils.showFieldError(vehicleCombo, vehicleError, "Please select a vehicle");
            } else {
                ValidationUtils.clearFieldError(vehicleCombo, vehicleError);
            }
        });

        // Query text validation
        queryArea.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(queryArea, queryError, "Please enter your question");
            } else if (val.length() < 10) {
                ValidationUtils.showFieldError(queryArea, queryError, "Query must be at least 10 characters");
            } else {
                ValidationUtils.clearFieldError(queryArea, queryError);
            }
        });
    }

    private void setupSubmitButtonValidation() {
        if (submitButton == null) return;

        submitButton.disableProperty().bind(
                vehicleCombo.valueProperty().isNull()
                        .or(customerNameField.textProperty().isEmpty())
                        .or(queryArea.textProperty().length().lessThan(10))
        );
    }

    private void loadVehicles() {
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            ObservableList<String> vehicleList = FXCollections.observableArrayList();
            for (Vehicle v : vehicles) {
                vehicleList.add(v.getRegistrationNumber() + " - " + v.getMake() + " " + v.getModel());
            }
            vehicleCombo.setItems(vehicleList);

            if (vehicles.isEmpty() && vehicleError != null) {
                vehicleError.setText("No vehicles available. Please add vehicles first.");
                vehicleError.setVisible(true);
            }
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to load vehicles: " + e.getMessage());
        }
    }

    private void loadQueries() {
        try {
            List<CustomerQuery> queries = customerQueryDAO.getAllQueries();
            queryList = FXCollections.observableArrayList(queries);
            queryTable.setItems(queryList);
            System.out.println("Loaded " + queries.size() + " queries");
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to load queries: " + e.getMessage());
        }
    }

    private void loadPendingQueries() {
        try {
            List<CustomerQuery> pending = customerQueryDAO.getPendingQueries();
            pendingList = FXCollections.observableArrayList(pending);
            pendingTable.setItems(pendingList);
            System.out.println("Loaded " + pending.size() + " pending queries");
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to load pending queries: " + e.getMessage());
        }
    }

    @FXML
    private void handleSubmitQuery() {
        // Final validation before submission
        if (vehicleCombo.getValue() == null) {
            ValidationUtils.showFieldError(vehicleCombo, vehicleError, "Please select a vehicle");
            return;
        }
        if (customerNameField.getText().trim().isEmpty()) {
            ValidationUtils.showFieldError(customerNameField, nameError, "Name is required");
            return;
        }
        if (!ValidationUtils.isValidName(customerNameField.getText())) {
            ValidationUtils.showFieldError(customerNameField, nameError, "Name must be 2-50 letters only");
            return;
        }
        if (queryArea.getText().trim().isEmpty()) {
            ValidationUtils.showFieldError(queryArea, queryError, "Please enter your query");
            return;
        }
        if (queryArea.getText().length() < 10) {
            ValidationUtils.showFieldError(queryArea, queryError, "Query must be at least 10 characters");
            return;
        }

        try {
            String selectedVehicle = vehicleCombo.getValue();
            String regNumber = selectedVehicle.split(" - ")[0];
            Vehicle vehicle = vehicleDAO.getVehicleByRegistration(regNumber);

            if (vehicle == null) {
                AlertUtil.showError("Error", "Vehicle not found");
                return;
            }

            int customerId = addOrGetCustomer(
                    customerNameField.getText().trim(),
                    emailField.getText().trim(),
                    phoneField.getText().trim()
            );

            if (customerId == 0) {
                AlertUtil.showError("Error", "Failed to create customer record. Please try again.");
                return;
            }

            CustomerQuery query = new CustomerQuery();
            query.setCustomerId(customerId);
            query.setVehicleId(vehicle.getVehicleId());
            query.setVehicleRegNumber(regNumber);
            query.setCustomerName(customerNameField.getText().trim());
            query.setQueryDate(LocalDate.now());
            query.setQueryText(queryArea.getText().trim());
            query.setStatus("PENDING");

            customerQueryDAO.addQuery(query);

            // Clear form
            vehicleCombo.setValue(null);
            customerNameField.clear();
            emailField.clear();
            phoneField.clear();
            queryArea.clear();

            // Clear error labels
            if (vehicleError != null) vehicleError.setVisible(false);
            if (nameError != null) nameError.setVisible(false);
            if (queryError != null) queryError.setVisible(false);

            AlertUtil.showInfo("Success", "Your query has been submitted successfully!\nYou will receive a response shortly.");

            loadQueries();
            loadPendingQueries();

        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to submit query: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private int addOrGetCustomer(String name, String email, String phone) {
        try {
            List<Customer> customers = customerDAO.getAllCustomers();

            Customer existingCustomer = customers.stream()
                    .filter(c -> c.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null);

            if (existingCustomer != null) {
                System.out.println("Customer found with ID: " + existingCustomer.getId());
                return existingCustomer.getId();
            }

            Customer newCustomer = new Customer();
            newCustomer.setName(name);
            newCustomer.setEmail(email.isEmpty() ? name.toLowerCase().replace(" ", ".") + "@email.com" : email);
            newCustomer.setPhone(phone.isEmpty() ? "00000000" : phone);
            newCustomer.setAddress("Not provided");
            newCustomer.setLicenseNumber("PENDING");

            customerDAO.addCustomer(newCustomer);
            System.out.println("New customer created with ID: " + newCustomer.getId());

            return newCustomer.getId();

        } catch (SQLException e) {
            System.err.println("Could not add/find customer: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    @FXML
    private void handleRespondToQuery() {
        if (selectedQuery == null) {
            AlertUtil.showWarning("No Selection", "Please select a query to respond to");
            return;
        }
        if (responseArea.getText().trim().isEmpty()) {
            if (responseError != null) {
                ValidationUtils.showFieldError(responseArea, responseError, "Please enter a response");
            } else {
                AlertUtil.showWarning("Validation", "Please enter a response");
            }
            return;
        }

        try {
            customerQueryDAO.respondToQuery(selectedQuery.getQueryId(), responseArea.getText().trim(), 1);

            AlertUtil.showInfo("Success", "Response sent successfully!");

            loadQueries();
            loadPendingQueries();

            selectedQuery = null;
            selectedQueryArea.clear();
            responseArea.clear();
            if (responseError != null) responseError.setVisible(false);

        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to send response: " + e.getMessage());
        }
    }

    // ==================== EDIT QUERY METHOD (UPDATE) ====================
    @FXML
    private void handleEditQuery() {
        if (selectedMyQuery == null) {
            AlertUtil.showWarning("No Selection", "Please select a query to edit");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selectedMyQuery.getQueryText());
        dialog.setTitle("Edit Query");
        dialog.setHeaderText("Edit your query");
        dialog.setContentText("Update your question:");

        dialog.showAndWait().ifPresent(newText -> {
            if (newText.trim().isEmpty()) {
                AlertUtil.showWarning("Validation", "Query text cannot be empty");
                return;
            }
            if (newText.length() < 10) {
                AlertUtil.showWarning("Validation", "Query must be at least 10 characters");
                return;
            }
            try {
                customerQueryDAO.updateQueryText(selectedMyQuery.getQueryId(), newText);
                loadQueries();
                loadPendingQueries();
                AlertUtil.showInfo("Success", "Query updated successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to update query: " + e.getMessage());
            }
        });
    }

    // ==================== REOPEN QUERY METHOD (UPDATE) ====================
    @FXML
    private void handleReopenQuery() {
        if (selectedQuery == null) {
            AlertUtil.showWarning("No Selection", "Please select a resolved query to reopen");
            return;
        }

        if ("PENDING".equals(selectedQuery.getStatus())) {
            AlertUtil.showWarning("Already Pending", "This query is already pending");
            return;
        }

        if (AlertUtil.showConfirmation("Confirm Reopen", "Reopen this query?\n\n" +
                "Customer: " + selectedQuery.getCustomerName() + "\n" +
                "Query: " + selectedQuery.getQueryText())) {
            try {
                customerQueryDAO.reopenQuery(selectedQuery.getQueryId());
                loadQueries();
                loadPendingQueries();
                AlertUtil.showInfo("Success", "Query reopened successfully!");

                selectedQuery = null;
                selectedQueryArea.clear();
                responseArea.clear();
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to reopen query: " + e.getMessage());
            }
        }
    }

    // ==================== DELETE MY QUERY METHOD ====================
    @FXML
    private void handleDeleteMyQuery() {
        if (selectedMyQuery == null) {
            AlertUtil.showWarning("No Selection", "Please select a query to delete from 'My Queries' table");
            return;
        }

        if (AlertUtil.showConfirmation("Confirm Delete",
                "Are you sure you want to delete this query?\n\n" +
                        "Query: " + selectedMyQuery.getQueryText() + "\n" +
                        "Date: " + selectedMyQuery.getQueryDate() + "\n\n" +
                        "This action cannot be undone.")) {

            try {
                customerQueryDAO.deleteQuery(selectedMyQuery.getQueryId());

                AlertUtil.showInfo("Success", "Query deleted successfully!");

                loadQueries();
                loadPendingQueries();

                selectedMyQuery = null;

            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete query: " + e.getMessage());
            }
        }
    }

    // ==================== DELETE PENDING QUERY METHOD (Admin) ====================
    @FXML
    private void handleDeletePendingQuery() {
        if (selectedQuery == null) {
            AlertUtil.showWarning("No Selection", "Please select a query to delete from 'Pending Queries' table");
            return;
        }

        if (AlertUtil.showConfirmation("Confirm Delete",
                "Are you sure you want to delete this pending query?\n\n" +
                        "Customer: " + selectedQuery.getCustomerName() + "\n" +
                        "Query: " + selectedQuery.getQueryText() + "\n" +
                        "Date: " + selectedQuery.getQueryDate() + "\n\n" +
                        "This action cannot be undone.")) {

            try {
                customerQueryDAO.deleteQuery(selectedQuery.getQueryId());

                AlertUtil.showInfo("Success", "Pending query deleted successfully!");

                loadQueries();
                loadPendingQueries();

                selectedQuery = null;
                selectedQueryArea.clear();
                responseArea.clear();
                if (responseError != null) responseError.setVisible(false);

            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete query: " + e.getMessage());
            }
        }
    }

    // ==================== DELETE OLD QUERIES METHOD (Admin) ====================
    @FXML
    private void handleDeleteOldQueries() {
        if (AlertUtil.showConfirmation("Confirm Delete", "Delete all resolved queries older than 30 days?")) {
            try {
                int deleted = customerQueryDAO.deleteOldResolvedQueries(LocalDate.now().minusDays(30));
                loadQueries();
                loadPendingQueries();
                AlertUtil.showInfo("Success", deleted + " old queries deleted successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete old queries: " + e.getMessage());
            }
        }
    }

    // ==================== SEARCH METHODS ====================
    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadQueries();
            return;
        }

        try {
            List<CustomerQuery> results = customerQueryDAO.searchQueries(searchTerm);
            queryList = FXCollections.observableArrayList(results);
            queryTable.setItems(queryList);
        } catch (SQLException e) {
            AlertUtil.showError("Search Error", "Failed to search: " + e.getMessage());
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadQueries();
    }

    @FXML
    private void handleRefresh() {
        loadQueries();
        loadPendingQueries();
        AlertUtil.showInfo("Refreshed", "Data refreshed from database");
    }
}