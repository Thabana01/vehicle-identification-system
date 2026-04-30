package com.example.vehicleidentificationsystem.model;

import java.time.LocalDate;

public class PoliceReport {
    private int reportId;
    private int vehicleId;
    private LocalDate reportDate;
    private String reportType;
    private String description;
    private String officerName;
    private String officerBadge;
    private String location;
    private String status;

    // Constructor with all fields
    public PoliceReport(int reportId, int vehicleId, LocalDate reportDate,
                        String reportType, String description, String officerName,
                        String officerBadge, String location, String status) {
        this.reportId = reportId;
        this.vehicleId = vehicleId;
        this.reportDate = reportDate;
        this.reportType = reportType;
        this.description = description;
        this.officerName = officerName;
        this.officerBadge = officerBadge;
        this.location = location;
        this.status = status;
    }

    // Your existing constructor (kept for backward compatibility)
    public PoliceReport(int reportId, int vehicleId, LocalDate reportDate,
                        String reportType, String description, String officerName) {
        this(reportId, vehicleId, reportDate, reportType, description, officerName, "", "", "ACTIVE");
    }

    // No-argument constructor
    public PoliceReport() {
        this(0, 0, LocalDate.now(), "", "", "", "", "", "ACTIVE");
    }

    // Getters and Setters
    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOfficerName() { return officerName; }
    public void setOfficerName(String officerName) { this.officerName = officerName; }

    public String getOfficerBadge() { return officerBadge; }
    public void setOfficerBadge(String officerBadge) { this.officerBadge = officerBadge; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}