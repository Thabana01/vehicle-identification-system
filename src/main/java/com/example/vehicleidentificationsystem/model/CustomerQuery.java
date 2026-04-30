package com.example.vehicleidentificationsystem.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class CustomerQuery {
    private int queryId;
    private int customerId;
    private int vehicleId;
    private LocalDate queryDate;
    private String queryText;
    private String responseText;
    private int respondedBy;
    private String status;
    private String customerName;
    private String vehicleRegNumber;

    // Full constructor
    public CustomerQuery(int queryId, int customerId, int vehicleId, LocalDate queryDate,
                         String queryText, String responseText, int respondedBy, String status) {
        this.queryId = queryId;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.queryDate = queryDate;
        this.queryText = queryText;
        this.responseText = responseText;
        this.respondedBy = respondedBy;
        this.status = status;
    }

    // No-argument constructor
    public CustomerQuery() {
        this(0, 0, 0, LocalDate.now(), "", "", 0, "PENDING");
    }

    // Getters and Setters
    public int getQueryId() { return queryId; }
    public void setQueryId(int queryId) { this.queryId = queryId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public LocalDate getQueryDate() { return queryDate; }
    public void setQueryDate(LocalDate queryDate) { this.queryDate = queryDate; }

    public String getQueryText() { return queryText; }
    public void setQueryText(String queryText) { this.queryText = queryText; }

    public String getResponseText() { return responseText; }
    public void setResponseText(String responseText) { this.responseText = responseText; }

    public int getRespondedBy() { return respondedBy; }
    public void setRespondedBy(int respondedBy) { this.respondedBy = respondedBy; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getVehicleRegNumber() { return vehicleRegNumber; }
    public void setVehicleRegNumber(String vehicleRegNumber) { this.vehicleRegNumber = vehicleRegNumber; }

    // JavaFX Property methods
    public ObjectProperty<LocalDate> queryDateProperty() {
        return new SimpleObjectProperty<>(queryDate);
    }
    public StringProperty queryTextProperty() {
        return new SimpleStringProperty(queryText);
    }
    public StringProperty responseTextProperty() {
        return new SimpleStringProperty(responseText);
    }
    public StringProperty statusProperty() {
        return new SimpleStringProperty(status);
    }
    public StringProperty customerNameProperty() {
        return new SimpleStringProperty(customerName);
    }
    public StringProperty vehicleRegNumberProperty() {
        return new SimpleStringProperty(vehicleRegNumber);
    }
}