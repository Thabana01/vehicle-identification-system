package com.example.vehicleidentificationsystem.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class CustomerQuery {
    private int queryId;
    private int customerId;
    private int vehicleId;
    private String vehicleRegNumber;
    private String customerName;
    private LocalDate queryDate;
    private String queryText;
    private String responseText;
    private int respondedBy;
    private String status;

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

    // Getters
    public int getQueryId() { return queryId; }
    public int getCustomerId() { return customerId; }
    public int getVehicleId() { return vehicleId; }
    public String getVehicleRegNumber() { return vehicleRegNumber; }
    public String getCustomerName() { return customerName; }
    public LocalDate getQueryDate() { return queryDate; }
    public String getQueryText() { return queryText; }
    public String getResponseText() { return responseText; }
    public int getRespondedBy() { return respondedBy; }
    public String getStatus() { return status; }

    // Setters
    public void setQueryId(int queryId) { this.queryId = queryId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setVehicleRegNumber(String vehicleRegNumber) { this.vehicleRegNumber = vehicleRegNumber; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setQueryDate(LocalDate queryDate) { this.queryDate = queryDate; }
    public void setQueryText(String queryText) { this.queryText = queryText; }
    public void setResponseText(String responseText) { this.responseText = responseText; }
    public void setRespondedBy(int respondedBy) { this.respondedBy = respondedBy; }
    public void setStatus(String status) { this.status = status; }

    // JavaFX Property methods
    public IntegerProperty queryIdProperty() { return new SimpleIntegerProperty(queryId); }
    public ObjectProperty<LocalDate> queryDateProperty() { return new SimpleObjectProperty<>(queryDate); }
    public StringProperty queryTextProperty() { return new SimpleStringProperty(queryText); }
    public StringProperty responseTextProperty() { return new SimpleStringProperty(responseText); }
    public StringProperty statusProperty() { return new SimpleStringProperty(status); }
    public StringProperty vehicleRegNumberProperty() { return new SimpleStringProperty(vehicleRegNumber); }
    public StringProperty customerNameProperty() { return new SimpleStringProperty(customerName); }
}