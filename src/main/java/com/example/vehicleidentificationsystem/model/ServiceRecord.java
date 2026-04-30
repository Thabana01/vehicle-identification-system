package com.example.vehicleidentificationsystem.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class ServiceRecord {
    private int serviceId;
    private int vehicleId;
    private LocalDate serviceDate;
    private String serviceType;
    private String description;
    private double cost;
    private String workshopName;
    private String mechanicName;
    private LocalDate nextServiceDate;
    private String status;

    // Constructor with all fields
    public ServiceRecord(int serviceId, int vehicleId, LocalDate serviceDate,
                         String serviceType, String description, double cost,
                         String workshopName, String mechanicName, LocalDate nextServiceDate, String status) {
        this.serviceId = serviceId;
        this.vehicleId = vehicleId;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
        this.workshopName = workshopName;
        this.mechanicName = mechanicName;
        this.nextServiceDate = nextServiceDate;
        this.status = status;
    }

    // No-argument constructor for JavaFX
    public ServiceRecord() {
    }

    // Getters and Setters
    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public String getWorkshopName() { return workshopName; }
    public void setWorkshopName(String workshopName) { this.workshopName = workshopName; }

    public String getMechanicName() { return mechanicName; }
    public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }

    public LocalDate getNextServiceDate() { return nextServiceDate; }
    public void setNextServiceDate(LocalDate nextServiceDate) { this.nextServiceDate = nextServiceDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // JavaFX Property methods
    public ObjectProperty<LocalDate> serviceDateProperty() {
        return new SimpleObjectProperty<>(serviceDate);
    }

    public StringProperty serviceTypeProperty() {
        return new SimpleStringProperty(serviceType);
    }

    public StringProperty descriptionProperty() {
        return new SimpleStringProperty(description);
    }

    public DoubleProperty costProperty() {
        return new SimpleDoubleProperty(cost);
    }

    public StringProperty workshopNameProperty() {
        return new SimpleStringProperty(workshopName);
    }

    public StringProperty mechanicNameProperty() {
        return new SimpleStringProperty(mechanicName);
    }
}