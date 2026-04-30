package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.WorkshopDAO;
import com.example.vehicleidentificationsystem.dao.VehicleDAO;
import com.example.vehicleidentificationsystem.model.ServiceRecord;
import com.example.vehicleidentificationsystem.model.Vehicle;
import com.example.vehicleidentificationsystem.util.AlertUtil;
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

public class WorkshopController implements Initializable {

    @FXML private ComboBox<String> vehicleSelector;
    @FXML private DatePicker serviceDate;
    @FXML private ComboBox<String> serviceType;
    @FXML private TextArea description;
    @FXML private TextField cost;
    @FXML private TextField workshopName;
    @FXML private TextField mechanicName;
    @FXML private TableView<ServiceRecord> serviceTable;
    @FXML private TableColumn<ServiceRecord, String> serviceDateCol;
    @FXML private TableColumn<ServiceRecord, String> serviceTypeCol;
    @FXML private TableColumn<ServiceRecord, String> serviceDescCol;
    @FXML private TableColumn<ServiceRecord, Double> serviceCostCol;
    @FXML private TableColumn<ServiceRecord, String> workshopCol;
    @FXML private TableColumn<ServiceRecord, String> mechanicCol;

    private WorkshopDAO workshopDAO;
    private VehicleDAO vehicleDAO;
    private ObservableList<ServiceRecord> serviceList;
    private ObservableList<String> vehicleRegNumbers;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            workshopDAO = new WorkshopDAO();
            vehicleDAO = new VehicleDAO();

            setupTableColumns();
            loadServiceRecords();
            loadVehicles();
            setupServiceTypes();

            serviceDate.setValue(LocalDate.now());

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Initialization Error", "Failed to initialize workshop module: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        serviceDateCol.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        serviceTypeCol.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        serviceDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        serviceCostCol.setCellValueFactory(new PropertyValueFactory<>("cost"));
        workshopCol.setCellValueFactory(new PropertyValueFactory<>("workshopName"));
        mechanicCol.setCellValueFactory(new PropertyValueFactory<>("mechanicName"));
    }

    private void loadServiceRecords() {
        try {
            List<ServiceRecord> records = workshopDAO.getAllServiceRecords();
            serviceList = FXCollections.observableArrayList(records);
            serviceTable.setItems(serviceList);
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to load service records: " + e.getMessage());
        }
    }

    private void loadVehicles() {
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            vehicleRegNumbers = FXCollections.observableArrayList();
            for (Vehicle v : vehicles) {
                vehicleRegNumbers.add(v.getRegistrationNumber());
            }
            vehicleSelector.setItems(vehicleRegNumbers);
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to load vehicles: " + e.getMessage());
        }
    }

    private void setupServiceTypes() {
        serviceType.setItems(FXCollections.observableArrayList(
                "Regular Maintenance",
                "Oil Change",
                "Brake Service",
                "Engine Repair",
                "Tire Rotation",
                "Major Service",
                "Air Conditioning Service",
                "Electrical Repair",
                "Transmission Service",
                "Battery Replacement",
                "Wheel Alignment",
                "Inspection"
        ));
    }

    @FXML
    private void handleAddServiceRecord() {
        if (vehicleSelector.getValue() == null) {
            AlertUtil.showWarning("Validation Error", "Please select a vehicle");
            return;
        }

        if (serviceType.getValue() == null) {
            AlertUtil.showWarning("Validation Error", "Please select service type");
            return;
        }

        if (cost.getText().isEmpty()) {
            AlertUtil.showWarning("Validation Error", "Please enter service cost");
            return;
        }

        try {
            String regNumber = vehicleSelector.getValue();
            Vehicle vehicle = vehicleDAO.getVehicleByRegistration(regNumber);

            if (vehicle == null) {
                AlertUtil.showError("Error", "Vehicle not found");
                return;
            }

            // Create ServiceRecord using parameterized constructor
            ServiceRecord record = new ServiceRecord(
                    0,
                    vehicle.getVehicleId(),
                    serviceDate.getValue(),
                    serviceType.getValue(),
                    description.getText(),
                    Double.parseDouble(cost.getText()),
                    workshopName.getText().isEmpty() ? "Unknown Workshop" : workshopName.getText(),
                    mechanicName.getText().isEmpty() ? "Unknown Mechanic" : mechanicName.getText(),
                    serviceDate.getValue().plusMonths(6),
                    "COMPLETED"
            );

            workshopDAO.addServiceRecord(record);
            loadServiceRecords();
            clearForm();
            AlertUtil.showInfo("Success", "Service record added successfully!");

        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Validation Error", "Please enter a valid cost amount");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to add service record: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditRecord() {
        ServiceRecord selected = serviceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a service record to edit");
            return;
        }

        AlertUtil.showInfo("Edit Record", "Edit functionality would open a dialog here");
    }

    @FXML
    private void handleDeleteRecord() {
        ServiceRecord selected = serviceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a service record to delete");
            return;
        }

        if (AlertUtil.showConfirmation("Confirm Delete", "Delete this service record?")) {
            try {
                workshopDAO.deleteServiceRecord(selected.getServiceId());
                loadServiceRecords();
                AlertUtil.showInfo("Success", "Service record deleted successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete record: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadServiceRecords();
        loadVehicles();
        AlertUtil.showInfo("Refreshed", "Workshop module data has been refreshed");
    }

    private void clearForm() {
        vehicleSelector.setValue(null);
        serviceDate.setValue(LocalDate.now());
        serviceType.setValue(null);
        description.clear();
        cost.clear();
        workshopName.clear();
        mechanicName.clear();
    }
}