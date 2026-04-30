package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.VehicleDAO;
import com.example.vehicleidentificationsystem.dao.CustomerDAO;
import com.example.vehicleidentificationsystem.model.Vehicle;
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
import java.time.Year;
import java.util.List;
import java.util.ResourceBundle;

public class VehicleController implements Initializable {

    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, String> regCol;
    @FXML private TableColumn<Vehicle, String> makeCol;
    @FXML private TableColumn<Vehicle, String> modelCol;
    @FXML private TableColumn<Vehicle, Integer> yearCol;
    @FXML private TableColumn<Vehicle, String> colorCol;
    @FXML private TableColumn<Vehicle, String> ownerCol;
    @FXML private TableColumn<Vehicle, String> vehicleStatusCol;
    @FXML private TextField searchField;

    private VehicleDAO vehicleDAO;
    private CustomerDAO customerDAO;
    private ObservableList<Vehicle> vehicleList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            vehicleDAO = new VehicleDAO();
            customerDAO = new CustomerDAO();
            setupTableColumns();
            loadVehicles();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupTableColumns() {
        regCol.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        makeCol.setCellValueFactory(new PropertyValueFactory<>("make"));
        modelCol.setCellValueFactory(new PropertyValueFactory<>("model"));
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));
        colorCol.setCellValueFactory(new PropertyValueFactory<>("color"));
        ownerCol.setCellValueFactory(new PropertyValueFactory<>("ownerName"));
        vehicleStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadVehicles() {
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            vehicleList = FXCollections.observableArrayList(vehicles);
            vehicleTable.setItems(vehicleList);
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to load vehicles: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddVehicle() {
        Dialog<Vehicle> dialog = new Dialog<>();
        dialog.setTitle("Add New Vehicle");
        dialog.setHeaderText("Enter Vehicle Information");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        // Create fields with error labels
        TextField regField = new TextField();
        regField.setPromptText("e.g., SBA1234A");
        Label regError = new Label();
        regError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        regError.setVisible(false);

        TextField makeField = new TextField();
        makeField.setPromptText("e.g., Toyota");
        Label makeError = new Label();
        makeError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        makeError.setVisible(false);

        TextField modelField = new TextField();
        modelField.setPromptText("e.g., Camry");
        Label modelError = new Label();
        modelError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        modelError.setVisible(false);

        TextField yearField = new TextField();
        yearField.setPromptText("e.g., 2020");
        Label yearError = new Label();
        yearError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        yearError.setVisible(false);

        TextField colorField = new TextField();
        colorField.setPromptText("e.g., Silver");
        Label colorError = new Label();
        colorError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        colorError.setVisible(false);

        TextField engineField = new TextField();
        engineField.setPromptText("Engine Number (optional)");
        TextField chassisField = new TextField();
        chassisField.setPromptText("Chassis Number (optional)");

        ComboBox<Customer> ownerCombo = new ComboBox<>();
        Label ownerError = new Label();
        ownerError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        ownerError.setVisible(false);

        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            if (customers.isEmpty()) {
                AlertUtil.showWarning("No Customers", "Please add a customer first");
                return;
            }
            ownerCombo.setItems(FXCollections.observableArrayList(customers));
            ownerCombo.setCellFactory(lv -> new ListCell<Customer>() {
                @Override
                protected void updateItem(Customer customer, boolean empty) {
                    super.updateItem(customer, empty);
                    setText(empty || customer == null ? null : customer.getName());
                }
            });
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to load customers");
            return;
        }

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE", "SOLD"));
        statusCombo.setValue("ACTIVE");

        // ==================== REGISTRATION VALIDATION ====================
        regField.textProperty().addListener((obs, old, val) -> {
            String upperVal = val.toUpperCase();
            if (!upperVal.equals(val)) {
                regField.setText(upperVal);
                return;
            }
            if (!ValidationUtils.isValidRegistrationNumber(val)) {
                ValidationUtils.showFieldError(regField, regError, "Format: ABC1234D (3 letters, 4 numbers, 1 letter)");
            } else {
                ValidationUtils.clearFieldError(regField, regError);
            }
            validateForm(regField, makeField, modelField, yearField, ownerCombo, saveButtonType, dialog);
        });

        // ==================== MAKE VALIDATION - LETTERS ONLY, NO NUMBERS ====================
        makeField.textProperty().addListener((obs, old, val) -> {
            // Allow only letters, spaces, and hyphens - block numbers
            if (!val.matches("[A-Za-z\\s\\-]*")) {
                makeField.setText(old);
                return;
            }
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(makeField, makeError, "Make is required");
            } else if (!ValidationUtils.isValidName(val)) {
                ValidationUtils.showFieldError(makeField, makeError, "Make must contain only letters (e.g., Toyota, Honda)");
            } else {
                ValidationUtils.clearFieldError(makeField, makeError);
            }
            validateForm(regField, makeField, modelField, yearField, ownerCombo, saveButtonType, dialog);
        });

        // ==================== MODEL VALIDATION - LETTERS AND NUMBERS, NO SPECIAL CHARS ====================
        modelField.textProperty().addListener((obs, old, val) -> {
            // Allow letters, numbers, spaces, and hyphens (for model like "CX-5")
            if (!val.matches("[A-Za-z0-9\\s\\-]*")) {
                modelField.setText(old);
                return;
            }
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(modelField, modelError, "Model is required");
            } else if (val.trim().length() < 2) {
                ValidationUtils.showFieldError(modelField, modelError, "Model must be at least 2 characters");
            } else {
                ValidationUtils.clearFieldError(modelField, modelError);
            }
            validateForm(regField, makeField, modelField, yearField, ownerCombo, saveButtonType, dialog);
        });

        // ==================== YEAR VALIDATION - NUMBERS ONLY ====================
        yearField.textProperty().addListener((obs, old, val) -> {
            // Allow only numbers
            if (!val.matches("\\d*")) {
                yearField.setText(old);
                return;
            }
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(yearField, yearError, "Year is required");
            } else {
                try {
                    int year = Integer.parseInt(val);
                    int currentYear = Year.now().getValue();
                    if (year < 1900 || year > currentYear + 1) {
                        ValidationUtils.showFieldError(yearField, yearError, "Year must be between 1900 and " + (currentYear + 1));
                    } else {
                        ValidationUtils.clearFieldError(yearField, yearError);
                    }
                } catch (NumberFormatException e) {
                    ValidationUtils.showFieldError(yearField, yearError, "Enter a valid year");
                }
            }
            validateForm(regField, makeField, modelField, yearField, ownerCombo, saveButtonType, dialog);
        });

        // ==================== COLOR VALIDATION - LETTERS ONLY ====================
        colorField.textProperty().addListener((obs, old, val) -> {
            // Allow only letters
            if (!val.matches("[A-Za-z]*")) {
                colorField.setText(old);
                return;
            }
            if (!val.trim().isEmpty() && val.trim().length() < 2) {
                ValidationUtils.showFieldError(colorField, colorError, "Color must be at least 2 characters");
            } else {
                ValidationUtils.clearFieldError(colorField, colorError);
            }
        });

        // ==================== OWNER VALIDATION ====================
        ownerCombo.valueProperty().addListener((obs, old, val) -> {
            if (val == null) {
                ValidationUtils.showFieldError(ownerCombo, ownerError, "Please select an owner");
            } else {
                ValidationUtils.clearFieldError(ownerCombo, ownerError);
            }
            validateForm(regField, makeField, modelField, yearField, ownerCombo, saveButtonType, dialog);
        });

        // Layout with error labels
        grid.add(new Label("Registration Number:*"), 0, 0);
        grid.add(regField, 1, 0);
        grid.add(regError, 2, 0);
        grid.add(new Label("Make:*"), 0, 1);
        grid.add(makeField, 1, 1);
        grid.add(makeError, 2, 1);
        grid.add(new Label("Model:*"), 0, 2);
        grid.add(modelField, 1, 2);
        grid.add(modelError, 2, 2);
        grid.add(new Label("Year:*"), 0, 3);
        grid.add(yearField, 1, 3);
        grid.add(yearError, 2, 3);
        grid.add(new Label("Color:"), 0, 4);
        grid.add(colorField, 1, 4);
        grid.add(colorError, 2, 4);
        grid.add(new Label("Engine Number:"), 0, 5);
        grid.add(engineField, 1, 5);
        grid.add(new Label("Chassis Number:"), 0, 6);
        grid.add(chassisField, 1, 6);
        grid.add(new Label("Owner:*"), 0, 7);
        grid.add(ownerCombo, 1, 7);
        grid.add(ownerError, 2, 7);
        grid.add(new Label("Status:"), 0, 8);
        grid.add(statusCombo, 1, 8);

        dialog.getDialogPane().setContent(grid);

        final Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Vehicle vehicle = new Vehicle();
                    vehicle.setRegistrationNumber(regField.getText().trim().toUpperCase());
                    vehicle.setMake(makeField.getText().trim());
                    vehicle.setModel(modelField.getText().trim());
                    vehicle.setYear(Integer.parseInt(yearField.getText().trim()));
                    vehicle.setColor(colorField.getText().trim());
                    vehicle.setEngineNumber(engineField.getText().trim());
                    vehicle.setChassisNumber(chassisField.getText().trim());
                    vehicle.setOwnerId(ownerCombo.getValue().getId());
                    vehicle.setOwnerName(ownerCombo.getValue().getName());
                    vehicle.setStatus(statusCombo.getValue());
                    return vehicle;
                } catch (NumberFormatException e) {
                    AlertUtil.showWarning("Validation", "Year must be a number");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(vehicle -> {
            try {
                vehicleDAO.addVehicle(vehicle);
                loadVehicles();
                AlertUtil.showInfo("Success", "Vehicle added successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to add vehicle: " + e.getMessage());
            }
        });
    }

    private void validateForm(TextField regField, TextField makeField, TextField modelField,
                              TextField yearField, ComboBox<Customer> ownerCombo,
                              ButtonType saveButtonType, Dialog<Vehicle> dialog) {
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);

        boolean isValid = ValidationUtils.isValidRegistrationNumber(regField.getText()) &&
                ValidationUtils.isValidName(makeField.getText()) &&
                !modelField.getText().trim().isEmpty() &&
                modelField.getText().trim().length() >= 2 &&
                !yearField.getText().trim().isEmpty() &&
                ownerCombo.getValue() != null;

        // Additional year validation
        if (!yearField.getText().trim().isEmpty()) {
            try {
                int year = Integer.parseInt(yearField.getText().trim());
                int currentYear = Year.now().getValue();
                if (year < 1900 || year > currentYear + 1) {
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                isValid = false;
            }
        }

        saveButton.setDisable(!isValid);
    }

    @FXML
    private void handleEditVehicle() {
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a vehicle to edit");
            return;
        }

        Dialog<Vehicle> dialog = new Dialog<>();
        dialog.setTitle("Edit Vehicle");
        dialog.setHeaderText("Edit Vehicle Information");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        TextField regField = new TextField(selected.getRegistrationNumber());
        regField.setEditable(false);

        TextField makeField = new TextField(selected.getMake());
        Label makeError = new Label();
        makeError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        makeError.setVisible(false);

        TextField modelField = new TextField(selected.getModel());
        Label modelError = new Label();
        modelError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        modelError.setVisible(false);

        TextField yearField = new TextField(String.valueOf(selected.getYear()));
        Label yearError = new Label();
        yearError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        yearError.setVisible(false);

        TextField colorField = new TextField(selected.getColor());
        TextField engineField = new TextField(selected.getEngineNumber());
        TextField chassisField = new TextField(selected.getChassisNumber());

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE", "SOLD"));
        statusCombo.setValue(selected.getStatus());

        // Edit validation
        makeField.textProperty().addListener((obs, old, val) -> {
            if (!val.matches("[A-Za-z\\s\\-]*")) {
                makeField.setText(old);
                return;
            }
            if (!ValidationUtils.isValidName(val)) {
                ValidationUtils.showFieldError(makeField, makeError, "Make must contain only letters");
            } else {
                ValidationUtils.clearFieldError(makeField, makeError);
            }
        });

        modelField.textProperty().addListener((obs, old, val) -> {
            if (!val.matches("[A-Za-z0-9\\s\\-]*")) {
                modelField.setText(old);
                return;
            }
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(modelField, modelError, "Model is required");
            } else {
                ValidationUtils.clearFieldError(modelField, modelError);
            }
        });

        yearField.textProperty().addListener((obs, old, val) -> {
            if (!val.matches("\\d*")) {
                yearField.setText(old);
                return;
            }
            if (!val.trim().isEmpty()) {
                try {
                    int year = Integer.parseInt(val);
                    int currentYear = Year.now().getValue();
                    if (year < 1900 || year > currentYear + 1) {
                        ValidationUtils.showFieldError(yearField, yearError, "Year must be between 1900 and " + (currentYear + 1));
                    } else {
                        ValidationUtils.clearFieldError(yearField, yearError);
                    }
                } catch (NumberFormatException e) {
                    ValidationUtils.showFieldError(yearField, yearError, "Enter a valid year");
                }
            }
        });

        grid.add(new Label("Registration Number:"), 0, 0);
        grid.add(regField, 1, 0);
        grid.add(new Label("Make:*"), 0, 1);
        grid.add(makeField, 1, 1);
        grid.add(makeError, 2, 1);
        grid.add(new Label("Model:*"), 0, 2);
        grid.add(modelField, 1, 2);
        grid.add(modelError, 2, 2);
        grid.add(new Label("Year:*"), 0, 3);
        grid.add(yearField, 1, 3);
        grid.add(yearError, 2, 3);
        grid.add(new Label("Color:"), 0, 4);
        grid.add(colorField, 1, 4);
        grid.add(new Label("Engine Number:"), 0, 5);
        grid.add(engineField, 1, 5);
        grid.add(new Label("Chassis Number:"), 0, 6);
        grid.add(chassisField, 1, 6);
        grid.add(new Label("Status:"), 0, 7);
        grid.add(statusCombo, 1, 7);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    selected.setMake(makeField.getText().trim());
                    selected.setModel(modelField.getText().trim());
                    selected.setYear(Integer.parseInt(yearField.getText().trim()));
                    selected.setColor(colorField.getText().trim());
                    selected.setEngineNumber(engineField.getText().trim());
                    selected.setChassisNumber(chassisField.getText().trim());
                    selected.setStatus(statusCombo.getValue());
                    return selected;
                } catch (NumberFormatException e) {
                    AlertUtil.showWarning("Validation", "Year must be a number");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(vehicle -> {
            try {
                vehicleDAO.updateVehicle(vehicle);
                loadVehicles();
                AlertUtil.showInfo("Success", "Vehicle updated successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to update: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleDeleteVehicle() {
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a vehicle to delete");
            return;
        }
        if (AlertUtil.showConfirmation("Confirm Delete", "Delete " + selected.getRegistrationNumber() + "?")) {
            try {
                vehicleDAO.deleteVehicle(selected.getVehicleId());
                loadVehicles();
                AlertUtil.showInfo("Success", "Vehicle deleted successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleViewDetails() {
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a vehicle");
            return;
        }
        String details = "Registration: " + selected.getRegistrationNumber() + "\n" +
                "Make: " + selected.getMake() + "\n" +
                "Model: " + selected.getModel() + "\n" +
                "Year: " + selected.getYear() + "\n" +
                "Color: " + selected.getColor() + "\n" +
                "Owner: " + selected.getOwnerName() + "\n" +
                "Status: " + selected.getStatus();
        AlertUtil.showInfo("Vehicle Details", details);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadVehicles();
            return;
        }
        try {
            List<Vehicle> results = vehicleDAO.searchVehicles(searchTerm);
            vehicleList = FXCollections.observableArrayList(results);
            vehicleTable.setItems(vehicleList);
        } catch (SQLException e) {
            AlertUtil.showError("Search Error", e.getMessage());
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadVehicles();
    }

    @FXML
    private void handleRefresh() {
        loadVehicles();
        AlertUtil.showInfo("Refreshed", "Vehicle list refreshed");
    }
}