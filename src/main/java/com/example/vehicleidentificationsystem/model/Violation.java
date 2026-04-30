package com.example.vehicleidentificationsystem.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class Violation {
    private int violationId;
    private int vehicleId;
    private LocalDate violationDate;
    private String violationType;
    private double fineAmount;
    private String status;
    private LocalDate paymentDate;
    private String issuingOfficer;

    // Full parameterized constructor
    public Violation(int violationId, int vehicleId, LocalDate violationDate,
                     String violationType, double fineAmount, String status,
                     LocalDate paymentDate, String issuingOfficer) {
        this.violationId = violationId;
        this.vehicleId = vehicleId;
        this.violationDate = violationDate;
        this.violationType = violationType;
        this.fineAmount = fineAmount;
        this.status = status;
        this.paymentDate = paymentDate;
        this.issuingOfficer = issuingOfficer;
    }

    // Simplified constructor (without paymentDate)
    public Violation(int violationId, int vehicleId, LocalDate violationDate,
                     String violationType, double fineAmount, String issuingOfficer) {
        this(violationId, vehicleId, violationDate, violationType, fineAmount, "Unpaid", null, issuingOfficer);
    }

    // No-argument constructor for JavaFX
    public Violation() {
        this(0, 0, LocalDate.now(), "", 0.0, "");
    }

    // Getters and Setters
    public int getViolationId() {
        return violationId;
    }

    public void setViolationId(int violationId) {
        this.violationId = violationId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDate getViolationDate() {
        return violationDate;
    }

    public void setViolationDate(LocalDate violationDate) {
        this.violationDate = violationDate;
    }

    public String getViolationType() {
        return violationType;
    }

    public void setViolationType(String violationType) {
        this.violationType = violationType;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = fineAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getIssuingOfficer() {
        return issuingOfficer;
    }

    public void setIssuingOfficer(String issuingOfficer) {
        this.issuingOfficer = issuingOfficer;
    }

    // JavaFX Property methods
    public ObjectProperty<LocalDate> violationDateProperty() {
        return new SimpleObjectProperty<>(violationDate);
    }

    public StringProperty violationTypeProperty() {
        return new SimpleStringProperty(violationType);
    }

    public DoubleProperty fineAmountProperty() {
        return new SimpleDoubleProperty(fineAmount);
    }

    public StringProperty statusProperty() {
        return new SimpleStringProperty(status);
    }

    public StringProperty issuingOfficerProperty() {
        return new SimpleStringProperty(issuingOfficer);
    }
}