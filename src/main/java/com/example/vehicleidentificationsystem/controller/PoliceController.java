package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.PoliceDAO;
import com.example.vehicleidentificationsystem.dao.VehicleDAO;
import com.example.vehicleidentificationsystem.model.Violation;
import com.example.vehicleidentificationsystem.model.Vehicle;
import com.example.vehicleidentificationsystem.util.AlertUtil;
import com.example.vehicleidentificationsystem.util.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class PoliceController implements Initializable {

    @FXML private ComboBox<String> violationVehicleSelector;
    @FXML private DatePicker violationDate;
    @FXML private ComboBox<String> violationType;
    @FXML private TextField fineAmount;
    @FXML private TextField officerName;
    @FXML private TableView<Violation> violationTable;
    @FXML private TableColumn<Violation, String> violationDateCol;
    @FXML private TableColumn<Violation, String> violationTypeCol;
    @FXML private TableColumn<Violation, Double> fineAmountCol;
    @FXML private TableColumn<Violation, String> violationStatusCol;
    @FXML private TableColumn<Violation, String> officerCol;

    // Error labels for validation
    @FXML private Label vehicleError;
    @FXML private Label violationTypeError;
    @FXML private Label fineAmountError;
    @FXML private Label officerError;

    // Submit button
    @FXML private Button addViolationButton;

    private PoliceDAO policeDAO;
    private VehicleDAO vehicleDAO;
    private ObservableList<Violation> violationList;
    private ObservableList<String> vehicleRegNumbers;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            policeDAO = new PoliceDAO();
            vehicleDAO = new VehicleDAO();

            setupTableColumns();
            loadViolations();
            loadVehiclesIntoDropdown();
            setupViolationTypes();
            setupValidation();

            violationDate.setValue(LocalDate.now());
            setupSubmitButtonValidation();

            System.out.println("PoliceController initialized");

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Initialization Error", "Failed to initialize: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        violationDateCol.setCellValueFactory(new PropertyValueFactory<>("violationDate"));
        violationTypeCol.setCellValueFactory(new PropertyValueFactory<>("violationType"));
        fineAmountCol.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        violationStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        officerCol.setCellValueFactory(new PropertyValueFactory<>("issuingOfficer"));
    }

    private void loadViolations() {
        try {
            List<Violation> violations = policeDAO.getAllViolations();
            violationList = FXCollections.observableArrayList(violations);
            violationTable.setItems(violationList);
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Database Error", "Failed to load violations: " + e.getMessage());
        }
    }

    private void loadVehiclesIntoDropdown() {
        try {
            System.out.println("=== LOADING VEHICLES ===");
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            System.out.println("Found " + vehicles.size() + " vehicles");

            vehicleRegNumbers = FXCollections.observableArrayList();

            for (Vehicle v : vehicles) {
                String regNumber = v.getRegistrationNumber();
                vehicleRegNumbers.add(regNumber);
                System.out.println("Added vehicle: " + regNumber);
            }

            violationVehicleSelector.setItems(vehicleRegNumbers);

            if (vehicles.isEmpty()) {
                violationVehicleSelector.setPromptText("No vehicles - add vehicles first");
                if (vehicleError != null) {
                    vehicleError.setText("No vehicles available. Please add vehicles first.");
                    vehicleError.setVisible(true);
                }
            } else {
                violationVehicleSelector.setPromptText("Select a vehicle");
                violationVehicleSelector.setValue(null);
                if (vehicleError != null) vehicleError.setVisible(false);
            }

        } catch (SQLException e) {
            System.err.println("Error loading vehicles: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.showError("Database Error", "Failed to load vehicles: " + e.getMessage());
        }
    }

    private void setupViolationTypes() {
        violationType.setItems(FXCollections.observableArrayList(
                "Speeding",
                "Illegal Parking",
                "Red Light Violation",
                "Drunk Driving",
                "No Seat Belt",
                "Using Phone While Driving",
                "Reckless Driving",
                "No Insurance",
                "Expired Road Tax",
                "Illegal Modification"
        ));
    }

    private void setupValidation() {
        // Vehicle selection validation
        if (violationVehicleSelector != null && vehicleError != null) {
            violationVehicleSelector.valueProperty().addListener((obs, old, val) -> {
                if (val == null) {
                    ValidationUtils.showFieldError(violationVehicleSelector, vehicleError, "Please select a vehicle");
                } else {
                    ValidationUtils.clearFieldError(violationVehicleSelector, vehicleError);
                }
            });
        }

        // Violation type validation
        if (violationType != null && violationTypeError != null) {
            violationType.valueProperty().addListener((obs, old, val) -> {
                if (val == null) {
                    ValidationUtils.showFieldError(violationType, violationTypeError, "Please select violation type");
                } else {
                    ValidationUtils.clearFieldError(violationType, violationTypeError);
                }
            });
        }

        // Fine amount validation with real-time checking
        if (fineAmount != null && fineAmountError != null) {
            fineAmount.textProperty().addListener((obs, old, val) -> {
                if (val.trim().isEmpty()) {
                    ValidationUtils.showFieldError(fineAmount, fineAmountError, "Fine amount is required");
                } else if (!ValidationUtils.isValidMoney(val)) {
                    ValidationUtils.showFieldError(fineAmount, fineAmountError, "Enter valid amount (e.g., 150 or 150.50)");
                } else {
                    double amount = Double.parseDouble(val);
                    if (amount <= 0) {
                        ValidationUtils.showFieldError(fineAmount, fineAmountError, "Fine amount must be greater than 0");
                    } else if (amount > 10000) {
                        ValidationUtils.showFieldError(fineAmount, fineAmountError, "Fine amount cannot exceed SGD 10,000");
                    } else {
                        ValidationUtils.clearFieldError(fineAmount, fineAmountError);
                    }
                }
            });
        }

        // Officer name validation (optional but with validation if provided)
        if (officerName != null && officerError != null) {
            officerName.textProperty().addListener((obs, old, val) -> {
                if (!val.trim().isEmpty() && !ValidationUtils.isValidName(val)) {
                    ValidationUtils.showFieldError(officerName, officerError, "Officer name must be 2-50 letters only");
                } else {
                    ValidationUtils.clearFieldError(officerName, officerError);
                }
            });
        }

        // Date validation - cannot be in future
        if (violationDate != null) {
            violationDate.valueProperty().addListener((obs, old, val) -> {
                if (val != null && val.isAfter(LocalDate.now())) {
                    AlertUtil.showWarning("Invalid Date", "Violation date cannot be in the future");
                    violationDate.setValue(LocalDate.now());
                }
            });
        }
    }

    private void setupSubmitButtonValidation() {
        if (addViolationButton == null) return;

        addViolationButton.disableProperty().bind(
                violationVehicleSelector.valueProperty().isNull()
                        .or(violationType.valueProperty().isNull())
                        .or(fineAmount.textProperty().isEmpty())
                        .or(fineAmount.textProperty().length().lessThan(1))
        );
    }

    @FXML
    private void handleAddViolation() {
        // Final validation before submission
        if (violationVehicleSelector.getValue() == null) {
            if (vehicleError != null) {
                ValidationUtils.showFieldError(violationVehicleSelector, vehicleError, "Please select a vehicle");
            }
            return;
        }

        if (violationType.getValue() == null) {
            if (violationTypeError != null) {
                ValidationUtils.showFieldError(violationType, violationTypeError, "Please select violation type");
            }
            return;
        }

        if (fineAmount.getText().isEmpty()) {
            if (fineAmountError != null) {
                ValidationUtils.showFieldError(fineAmount, fineAmountError, "Fine amount is required");
            }
            return;
        }

        if (!ValidationUtils.isValidMoney(fineAmount.getText())) {
            if (fineAmountError != null) {
                ValidationUtils.showFieldError(fineAmount, fineAmountError, "Enter valid amount (e.g., 150 or 150.50)");
            }
            return;
        }

        double amount = Double.parseDouble(fineAmount.getText());
        if (amount <= 0) {
            if (fineAmountError != null) {
                ValidationUtils.showFieldError(fineAmount, fineAmountError, "Fine amount must be greater than 0");
            }
            return;
        }

        if (amount > 10000) {
            if (fineAmountError != null) {
                ValidationUtils.showFieldError(fineAmount, fineAmountError, "Fine amount cannot exceed SGD 10,000");
            }
            return;
        }

        try {
            String regNumber = violationVehicleSelector.getValue();
            Vehicle vehicle = vehicleDAO.getVehicleByRegistration(regNumber);

            if (vehicle == null) {
                AlertUtil.showError("Error", "Vehicle not found");
                return;
            }

            Violation violation = new Violation();
            violation.setVehicleId(vehicle.getVehicleId());
            violation.setViolationDate(violationDate.getValue());
            violation.setViolationType(violationType.getValue());
            violation.setFineAmount(amount);
            violation.setStatus("Unpaid");
            violation.setIssuingOfficer(officerName.getText().trim().isEmpty() ? "Unknown Officer" : officerName.getText().trim());

            policeDAO.addViolation(violation);
            loadViolations();
            clearForm();
            AlertUtil.showInfo("Success", "Violation recorded successfully!");

        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Validation Error", "Please enter a valid fine amount");
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Database Error", "Failed to add violation: " + e.getMessage());
        }
    }

    @FXML
    private void handleMarkAsPaid() {
        Violation selected = violationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a violation to mark as paid");
            return;
        }

        if ("Paid".equals(selected.getStatus())) {
            AlertUtil.showWarning("Already Paid", "This violation has already been marked as paid");
            return;
        }

        if (AlertUtil.showConfirmation("Confirm Payment", "Mark violation as paid?")) {
            try {
                policeDAO.markAsPaid(selected.getViolationId(), LocalDate.now());
                loadViolations();
                AlertUtil.showInfo("Success", "Violation marked as paid!");
            } catch (SQLException e) {
                e.printStackTrace();
                AlertUtil.showError("Error", "Failed to update violation: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleGenerateReport() {
        try {
            List<Violation> unpaidViolations = policeDAO.getUnpaidViolations();
            double totalFines = policeDAO.getTotalUnpaidFineAmount();

            StringBuilder report = new StringBuilder();
            report.append("=== POLICE VIOLATION REPORT ===\n\n");
            report.append("Report Date: ").append(LocalDate.now()).append("\n\n");
            report.append("Total Unpaid Violations: ").append(unpaidViolations.size()).append("\n");
            report.append("Total Outstanding Fines: SGD ").append(String.format("%.2f", totalFines)).append("\n");

            AlertUtil.showInfo("Violation Report", report.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to generate report: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadVehiclesIntoDropdown();
        loadViolations();
        AlertUtil.showInfo("Refreshed", "Police module data refreshed");
    }

    private void clearForm() {
        violationVehicleSelector.setValue(null);
        violationDate.setValue(LocalDate.now());
        violationType.setValue(null);
        fineAmount.clear();
        officerName.clear();

        // Clear error labels
        if (vehicleError != null) vehicleError.setVisible(false);
        if (violationTypeError != null) violationTypeError.setVisible(false);
        if (fineAmountError != null) fineAmountError.setVisible(false);
        if (officerError != null) officerError.setVisible(false);
    }
}