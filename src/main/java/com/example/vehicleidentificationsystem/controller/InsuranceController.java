package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.InsuranceDAO;
import com.example.vehicleidentificationsystem.dao.VehicleDAO;
import com.example.vehicleidentificationsystem.model.Insurance;
import com.example.vehicleidentificationsystem.model.Vehicle;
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

public class InsuranceController implements Initializable {

    @FXML private TableView<Insurance> insuranceTable;
    @FXML private TableColumn<Insurance, String> policyCol;
    @FXML private TableColumn<Insurance, String> vehicleCol;
    @FXML private TableColumn<Insurance, String> providerCol;
    @FXML private TableColumn<Insurance, LocalDate> startDateCol;
    @FXML private TableColumn<Insurance, LocalDate> endDateCol;
    @FXML private TableColumn<Insurance, Double> premiumCol;
    @FXML private TableColumn<Insurance, String> coverageCol;
    @FXML private TableColumn<Insurance, String> statusCol;

    @FXML private Label totalPoliciesLabel;
    @FXML private Label activePoliciesLabel;
    @FXML private Label expiredPoliciesLabel;

    private InsuranceDAO insuranceDAO;
    private VehicleDAO vehicleDAO;
    private ObservableList<Insurance> insuranceList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            insuranceDAO = new InsuranceDAO();
            vehicleDAO = new VehicleDAO();
            setupTableColumns();
            loadInsurance();
            loadStatistics();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Initialization Error", "Failed to initialize insurance module: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        policyCol.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        vehicleCol.setCellValueFactory(new PropertyValueFactory<>("vehicleRegNumber"));
        providerCol.setCellValueFactory(new PropertyValueFactory<>("provider"));
        startDateCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endDateCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        premiumCol.setCellValueFactory(new PropertyValueFactory<>("premium"));
        coverageCol.setCellValueFactory(new PropertyValueFactory<>("coverage"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadInsurance() {
        try {
            List<Insurance> insurances = insuranceDAO.getAllInsurance();
            insuranceList = FXCollections.observableArrayList(insurances);
            insuranceTable.setItems(insuranceList);
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to load insurance: " + e.getMessage());
        }
    }

    private void loadStatistics() {
        try {
            int total = insuranceDAO.getAllInsurance().size();
            int active = insuranceDAO.getActiveInsurance().size();
            int expired = insuranceDAO.getExpiredInsurance().size();

            totalPoliciesLabel.setText(String.valueOf(total));
            activePoliciesLabel.setText(String.valueOf(active));
            expiredPoliciesLabel.setText(String.valueOf(expired));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddInsurance() {
        Dialog<Insurance> dialog = new Dialog<>();
        dialog.setTitle("Add Insurance Policy");
        dialog.setHeaderText("Enter Insurance Information");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        // Vehicle selector
        ComboBox<Vehicle> vehicleCombo = new ComboBox<>();
        Label vehicleError = new Label();
        vehicleError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        vehicleError.setVisible(false);

        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            if (vehicles.isEmpty()) {
                vehicleError.setText("No vehicles available. Please add a vehicle first.");
                vehicleError.setVisible(true);
            }
            vehicleCombo.setItems(FXCollections.observableArrayList(vehicles));
            vehicleCombo.setCellFactory(lv -> new ListCell<Vehicle>() {
                @Override
                protected void updateItem(Vehicle vehicle, boolean empty) {
                    super.updateItem(vehicle, empty);
                    setText(empty || vehicle == null ? null : vehicle.getRegistrationNumber() + " - " + vehicle.getMake() + " " + vehicle.getModel());
                }
            });
            vehicleCombo.setButtonCell(new ListCell<Vehicle>() {
                @Override
                protected void updateItem(Vehicle vehicle, boolean empty) {
                    super.updateItem(vehicle, empty);
                    setText(empty || vehicle == null ? null : vehicle.getRegistrationNumber());
                }
            });
        } catch (SQLException e) {
            e.printStackTrace();
        }

        TextField policyField = new TextField();
        policyField.setPromptText("Policy Number");
        Label policyError = new Label();
        policyError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        policyError.setVisible(false);

        TextField providerField = new TextField();
        providerField.setPromptText("Insurance Provider");
        Label providerError = new Label();
        providerError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        providerError.setVisible(false);

        DatePicker startDate = new DatePicker(LocalDate.now());
        Label startDateError = new Label();
        startDateError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        startDateError.setVisible(false);

        DatePicker endDate = new DatePicker(LocalDate.now().plusYears(1));
        Label endDateError = new Label();
        endDateError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        endDateError.setVisible(false);

        TextField premiumField = new TextField();
        premiumField.setPromptText("Premium Amount (SGD)");
        Label premiumError = new Label();
        premiumError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        premiumError.setVisible(false);

        TextArea coverageArea = new TextArea();
        coverageArea.setPromptText("Coverage Details");
        coverageArea.setPrefHeight(60);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "EXPIRED", "CANCELLED"));
        statusCombo.setValue("ACTIVE");

        // Real-time validation listeners
        vehicleCombo.valueProperty().addListener((obs, old, val) -> {
            if (val == null) {
                vehicleError.setText("Please select a vehicle");
                vehicleError.setVisible(true);
            } else {
                vehicleError.setVisible(false);
            }
        });

        policyField.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                policyError.setText("Policy number is required");
                policyError.setVisible(true);
                ValidationUtils.showFieldError(policyField, policyError, "Policy number is required");
            } else if (val.length() < 5) {
                policyError.setText("Policy number must be at least 5 characters");
                policyError.setVisible(true);
                ValidationUtils.showFieldError(policyField, policyError, "Policy number must be at least 5 characters");
            } else {
                ValidationUtils.clearFieldError(policyField, policyError);
            }
        });

        providerField.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(providerField, providerError, "Provider name is required");
            } else if (!ValidationUtils.isValidName(val)) {
                ValidationUtils.showFieldError(providerField, providerError, "Provider name must be 2-50 letters");
            } else {
                ValidationUtils.clearFieldError(providerField, providerError);
            }
        });

        startDate.valueProperty().addListener((obs, old, val) -> {
            if (val == null) {
                ValidationUtils.showFieldError(startDate, startDateError, "Start date is required");
            } else {
                ValidationUtils.clearFieldError(startDate, startDateError);
            }
            validateEndDate(endDate, startDate, endDateError);
        });

        endDate.valueProperty().addListener((obs, old, val) -> {
            validateEndDate(endDate, startDate, endDateError);
        });

        premiumField.textProperty().addListener((obs, old, val) -> {
            if (!ValidationUtils.isValidMoney(val)) {
                ValidationUtils.showFieldError(premiumField, premiumError, "Enter valid amount (e.g., 1200 or 1200.50)");
            } else {
                ValidationUtils.clearFieldError(premiumField, premiumError);
            }
        });

        // Layout
        grid.add(new Label("Vehicle:*"), 0, 0);
        grid.add(vehicleCombo, 1, 0);
        grid.add(vehicleError, 2, 0);
        grid.add(new Label("Policy Number:*"), 0, 1);
        grid.add(policyField, 1, 1);
        grid.add(policyError, 2, 1);
        grid.add(new Label("Provider:*"), 0, 2);
        grid.add(providerField, 1, 2);
        grid.add(providerError, 2, 2);
        grid.add(new Label("Start Date:*"), 0, 3);
        grid.add(startDate, 1, 3);
        grid.add(startDateError, 2, 3);
        grid.add(new Label("End Date:*"), 0, 4);
        grid.add(endDate, 1, 4);
        grid.add(endDateError, 2, 4);
        grid.add(new Label("Premium (SGD):*"), 0, 5);
        grid.add(premiumField, 1, 5);
        grid.add(premiumError, 2, 5);
        grid.add(new Label("Coverage:"), 0, 6);
        grid.add(coverageArea, 1, 6);
        grid.add(new Label("Status:"), 0, 7);
        grid.add(statusCombo, 1, 7);

        dialog.getDialogPane().setContent(grid);

        final Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        // Enable save button only when all validations pass
        vehicleCombo.valueProperty().addListener((obs, old, val) ->
                saveButton.setDisable(val == null || policyField.getText().trim().isEmpty() ||
                        providerField.getText().trim().isEmpty() || startDate.getValue() == null ||
                        endDate.getValue() == null || !ValidationUtils.isValidMoney(premiumField.getText())));

        policyField.textProperty().addListener((obs, old, val) ->
                saveButton.setDisable(vehicleCombo.getValue() == null || val.trim().isEmpty() ||
                        providerField.getText().trim().isEmpty() || startDate.getValue() == null ||
                        endDate.getValue() == null || !ValidationUtils.isValidMoney(premiumField.getText())));

        providerField.textProperty().addListener((obs, old, val) ->
                saveButton.setDisable(vehicleCombo.getValue() == null || policyField.getText().trim().isEmpty() ||
                        val.trim().isEmpty() || startDate.getValue() == null ||
                        endDate.getValue() == null || !ValidationUtils.isValidMoney(premiumField.getText())));

        startDate.valueProperty().addListener((obs, old, val) ->
                saveButton.setDisable(vehicleCombo.getValue() == null || policyField.getText().trim().isEmpty() ||
                        providerField.getText().trim().isEmpty() || val == null ||
                        endDate.getValue() == null || !ValidationUtils.isValidMoney(premiumField.getText())));

        premiumField.textProperty().addListener((obs, old, val) ->
                saveButton.setDisable(vehicleCombo.getValue() == null || policyField.getText().trim().isEmpty() ||
                        providerField.getText().trim().isEmpty() || startDate.getValue() == null ||
                        endDate.getValue() == null || !ValidationUtils.isValidMoney(val)));

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Insurance insurance = new Insurance();
                    insurance.setVehicleId(vehicleCombo.getValue().getVehicleId());
                    insurance.setVehicleRegNumber(vehicleCombo.getValue().getRegistrationNumber());
                    insurance.setPolicyNumber(policyField.getText().trim().toUpperCase());
                    insurance.setProvider(providerField.getText().trim());
                    insurance.setStartDate(startDate.getValue());
                    insurance.setEndDate(endDate.getValue());
                    insurance.setPremium(Double.parseDouble(premiumField.getText().trim()));
                    insurance.setCoverage(coverageArea.getText().trim());
                    insurance.setStatus(statusCombo.getValue());
                    return insurance;
                } catch (NumberFormatException e) {
                    AlertUtil.showWarning("Validation", "Please enter a valid premium amount");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(insurance -> {
            try {
                insuranceDAO.addInsurance(insurance);
                loadInsurance();
                loadStatistics();
                AlertUtil.showInfo("Success", "Insurance policy added successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to add insurance: " + e.getMessage());
            }
        });
    }

    private void validateEndDate(DatePicker endDate, DatePicker startDate, Label endDateError) {
        if (endDate.getValue() == null) {
            ValidationUtils.showFieldError(endDate, endDateError, "End date is required");
        } else if (startDate.getValue() != null && endDate.getValue().isBefore(startDate.getValue())) {
            ValidationUtils.showFieldError(endDate, endDateError, "End date must be after start date");
        } else if (endDate.getValue().isBefore(LocalDate.now())) {
            ValidationUtils.showFieldError(endDate, endDateError, "End date cannot be in the past");
        } else {
            ValidationUtils.clearFieldError(endDate, endDateError);
        }
    }

    @FXML
    private void handleEditInsurance() {
        Insurance selected = insuranceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select an insurance policy to edit");
            return;
        }

        Dialog<Insurance> dialog = new Dialog<>();
        dialog.setTitle("Edit Insurance Policy");
        dialog.setHeaderText("Edit Insurance Information");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        TextField policyField = new TextField(selected.getPolicyNumber());
        policyField.setEditable(false);

        TextField providerField = new TextField(selected.getProvider());
        Label providerError = new Label();
        providerError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        providerError.setVisible(false);

        DatePicker startDate = new DatePicker(selected.getStartDate());
        DatePicker endDate = new DatePicker(selected.getEndDate());
        Label endDateError = new Label();
        endDateError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        endDateError.setVisible(false);

        TextField premiumField = new TextField(String.valueOf(selected.getPremium()));
        Label premiumError = new Label();
        premiumError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        premiumError.setVisible(false);

        TextArea coverageArea = new TextArea(selected.getCoverage());
        coverageArea.setPrefHeight(60);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "EXPIRED", "CANCELLED"));
        statusCombo.setValue(selected.getStatus());

        // Validation listeners
        providerField.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                ValidationUtils.showFieldError(providerField, providerError, "Provider name is required");
            } else {
                ValidationUtils.clearFieldError(providerField, providerError);
            }
        });

        endDate.valueProperty().addListener((obs, old, val) -> {
            if (val != null && startDate.getValue() != null && val.isBefore(startDate.getValue())) {
                ValidationUtils.showFieldError(endDate, endDateError, "End date must be after start date");
            } else {
                ValidationUtils.clearFieldError(endDate, endDateError);
            }
        });

        premiumField.textProperty().addListener((obs, old, val) -> {
            if (!ValidationUtils.isValidMoney(val)) {
                ValidationUtils.showFieldError(premiumField, premiumError, "Enter valid amount");
            } else {
                ValidationUtils.clearFieldError(premiumField, premiumError);
            }
        });

        grid.add(new Label("Policy Number:"), 0, 0);
        grid.add(policyField, 1, 0);
        grid.add(new Label("Provider:*"), 0, 1);
        grid.add(providerField, 1, 1);
        grid.add(providerError, 2, 1);
        grid.add(new Label("Start Date:"), 0, 2);
        grid.add(startDate, 1, 2);
        grid.add(new Label("End Date:*"), 0, 3);
        grid.add(endDate, 1, 3);
        grid.add(endDateError, 2, 3);
        grid.add(new Label("Premium (SGD):*"), 0, 4);
        grid.add(premiumField, 1, 4);
        grid.add(premiumError, 2, 4);
        grid.add(new Label("Coverage:"), 0, 5);
        grid.add(coverageArea, 1, 5);
        grid.add(new Label("Status:"), 0, 6);
        grid.add(statusCombo, 1, 6);

        dialog.getDialogPane().setContent(grid);

        final Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(false);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                selected.setProvider(providerField.getText().trim());
                selected.setEndDate(endDate.getValue());
                selected.setPremium(Double.parseDouble(premiumField.getText().trim()));
                selected.setCoverage(coverageArea.getText().trim());
                selected.setStatus(statusCombo.getValue());
                return selected;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(insurance -> {
            try {
                insuranceDAO.updateInsurance(insurance);
                loadInsurance();
                loadStatistics();
                AlertUtil.showInfo("Success", "Insurance policy updated successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to update insurance: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleDeleteInsurance() {
        Insurance selected = insuranceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select an insurance policy to delete");
            return;
        }
        if (AlertUtil.showConfirmation("Confirm Delete", "Delete insurance policy " + selected.getPolicyNumber() + "?")) {
            try {
                insuranceDAO.deleteInsurance(selected.getInsuranceId());
                loadInsurance();
                loadStatistics();
                AlertUtil.showInfo("Success", "Insurance policy deleted successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleViewExpired() {
        try {
            List<Insurance> expired = insuranceDAO.getExpiredInsurance();
            insuranceList = FXCollections.observableArrayList(expired);
            insuranceTable.setItems(insuranceList);
            AlertUtil.showInfo("Expired Policies", "Showing " + expired.size() + " expired policies");
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to load expired policies: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadInsurance();
        loadStatistics();
        AlertUtil.showInfo("Refreshed", "Insurance list refreshed");
    }
}