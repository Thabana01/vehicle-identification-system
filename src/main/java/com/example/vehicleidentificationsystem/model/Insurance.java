package com.example.vehicleidentificationsystem.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class Insurance {
    private int insuranceId;
    private int vehicleId;
    private String vehicleRegNumber;
    private String policyNumber;
    private String provider;
    private LocalDate startDate;
    private LocalDate endDate;
    private double premium;
    private String status;
    private String coverage;

    // Full constructor
    public Insurance(int insuranceId, int vehicleId, String policyNumber, String provider,
                     LocalDate startDate, LocalDate endDate, double premium, String status, String coverage) {
        this.insuranceId = insuranceId;
        this.vehicleId = vehicleId;
        this.policyNumber = policyNumber;
        this.provider = provider;
        this.startDate = startDate;
        this.endDate = endDate;
        this.premium = premium;
        this.status = status;
        this.coverage = coverage;
    }

    // No-argument constructor
    public Insurance() {
        this(0, 0, "", "", LocalDate.now(), LocalDate.now().plusYears(1), 0.0, "ACTIVE", "");
    }

    // Getters
    public int getInsuranceId() { return insuranceId; }
    public int getVehicleId() { return vehicleId; }
    public String getVehicleRegNumber() { return vehicleRegNumber; }
    public String getPolicyNumber() { return policyNumber; }
    public String getProvider() { return provider; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getPremium() { return premium; }
    public String getStatus() { return status; }
    public String getCoverage() { return coverage; }

    // Setters
    public void setInsuranceId(int insuranceId) { this.insuranceId = insuranceId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setVehicleRegNumber(String vehicleRegNumber) { this.vehicleRegNumber = vehicleRegNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public void setProvider(String provider) { this.provider = provider; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setPremium(double premium) { this.premium = premium; }
    public void setStatus(String status) { this.status = status; }
    public void setCoverage(String coverage) { this.coverage = coverage; }

    // JavaFX Property methods
    public StringProperty policyNumberProperty() {
        return new SimpleStringProperty(policyNumber);
    }

    public StringProperty providerProperty() {
        return new SimpleStringProperty(provider);
    }

    public ObjectProperty<LocalDate> startDateProperty() {
        return new SimpleObjectProperty<>(startDate);
    }

    public ObjectProperty<LocalDate> endDateProperty() {
        return new SimpleObjectProperty<>(endDate);
    }

    public DoubleProperty premiumProperty() {
        return new SimpleDoubleProperty(premium);
    }

    public StringProperty statusProperty() {
        return new SimpleStringProperty(status);
    }

    public StringProperty vehicleRegNumberProperty() {
        return new SimpleStringProperty(vehicleRegNumber);
    }
}