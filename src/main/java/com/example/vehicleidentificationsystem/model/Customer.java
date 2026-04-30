package com.example.vehicleidentificationsystem.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class Customer extends Person {
    private String address;
    private String licenseNumber;
    private LocalDate dateOfBirth;
    private int userId;

    // Constructor with all fields
    public Customer(int id, String name, String address, String phone, String email,
                    String licenseNumber, LocalDate dateOfBirth) {
        super(id, name, phone, email);
        this.address = address;
        this.licenseNumber = licenseNumber;
        this.dateOfBirth = dateOfBirth;
    }

    // No-argument constructor
    public Customer() {
        super(0, "", "", "");
    }

    // Getters and Setters
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @Override
    public String getDetails() {
        return String.format("Customer: %s | Address: %s | Phone: %s | License: %s",
                name, address, phone, licenseNumber);
    }

    // JavaFX Property methods
    public StringProperty nameProperty() {
        return new SimpleStringProperty(name);
    }

    public StringProperty emailProperty() {
        return new SimpleStringProperty(email);
    }

    public StringProperty phoneProperty() {
        return new SimpleStringProperty(phone);
    }

    public StringProperty addressProperty() {
        return new SimpleStringProperty(address);
    }

    public StringProperty licenseNumberProperty() {
        return new SimpleStringProperty(licenseNumber);
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}