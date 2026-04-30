package com.example.vehicleidentificationsystem.model;

import javafx.beans.property.*;

public class Vehicle {
    private int vehicleId;
    private String registrationNumber;
    private String make;
    private String model;
    private int year;
    private String color;
    private String engineNumber;
    private String chassisNumber;
    private int ownerId;
    private String ownerName;
    private String status;

    // Full constructor
    public Vehicle(int vehicleId, String registrationNumber, String make, String model,
                   int year, String color, String engineNumber, String chassisNumber,
                   int ownerId, String status) {
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.color = color;
        this.engineNumber = engineNumber;
        this.chassisNumber = chassisNumber;
        this.ownerId = ownerId;
        this.status = status;
    }

    // No-argument constructor
    public Vehicle() {
        this(0, "", "", "", 0, "", "", "", 0, "ACTIVE");
    }

    // Getters
    public int getVehicleId() { return vehicleId; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getColor() { return color; }
    public String getEngineNumber() { return engineNumber; }
    public String getChassisNumber() { return chassisNumber; }
    public int getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }
    public String getStatus() { return status; }

    // Setters
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(int year) { this.year = year; }
    public void setColor(String color) { this.color = color; }
    public void setEngineNumber(String engineNumber) { this.engineNumber = engineNumber; }
    public void setChassisNumber(String chassisNumber) { this.chassisNumber = chassisNumber; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void setStatus(String status) { this.status = status; }

    // JavaFX Property methods
    public StringProperty registrationNumberProperty() {
        return new SimpleStringProperty(registrationNumber);
    }

    public StringProperty makeProperty() {
        return new SimpleStringProperty(make);
    }

    public StringProperty modelProperty() {
        return new SimpleStringProperty(model);
    }

    public IntegerProperty yearProperty() {
        return new SimpleIntegerProperty(year);
    }

    public StringProperty colorProperty() {
        return new SimpleStringProperty(color);
    }

    public StringProperty ownerNameProperty() {
        return new SimpleStringProperty(ownerName);
    }

    public StringProperty statusProperty() {
        return new SimpleStringProperty(status);
    }
}