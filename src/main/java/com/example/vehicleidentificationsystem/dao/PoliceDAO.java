package com.example.vehicleidentificationsystem.dao;

import com.example.vehicleidentificationsystem.model.PoliceReport;
import com.example.vehicleidentificationsystem.model.Violation;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PoliceDAO {

    public void addPoliceReport(PoliceReport report) throws SQLException {
        String sql = "INSERT INTO PoliceReport (vehicle_id, report_date, report_type, description, officer_name, officer_badge, location, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, report.getVehicleId());
            pstmt.setDate(2, Date.valueOf(report.getReportDate()));
            pstmt.setString(3, report.getReportType());
            pstmt.setString(4, report.getDescription());
            pstmt.setString(5, report.getOfficerName());
            pstmt.setString(6, report.getOfficerBadge());
            pstmt.setString(7, report.getLocation());
            pstmt.setString(8, report.getStatus());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                report.setReportId(rs.getInt(1));
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("Error adding police report: " + e.getMessage());
            throw e;
        }
    }

    public void addViolation(Violation violation) throws SQLException {
        String sql = "INSERT INTO Violation (vehicle_id, violation_date, violation_type, fine_amount, status, payment_date, issuing_officer) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, violation.getVehicleId());
            pstmt.setDate(2, Date.valueOf(violation.getViolationDate()));
            pstmt.setString(3, violation.getViolationType());
            pstmt.setDouble(4, violation.getFineAmount());
            pstmt.setString(5, violation.getStatus());
            pstmt.setDate(6, violation.getPaymentDate() != null ? Date.valueOf(violation.getPaymentDate()) : null);
            pstmt.setString(7, violation.getIssuingOfficer());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                violation.setViolationId(rs.getInt(1));
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("Error adding violation: " + e.getMessage());
            throw e;
        }
    }

    public List<Violation> getViolationsByVehicle(int vehicleId) throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT * FROM Violation WHERE vehicle_id = ? ORDER BY violation_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Violation violation = new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date").toLocalDate(),
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status"),
                        rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null,
                        rs.getString("issuing_officer")
                );
                violations.add(violation);
            }
        } catch (SQLException e) {
            System.err.println("Error getting violations by vehicle: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    public List<Violation> getAllViolations() throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT * FROM Violation ORDER BY violation_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Violation violation = new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date").toLocalDate(),
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status"),
                        rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null,
                        rs.getString("issuing_officer")
                );
                violations.add(violation);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all violations: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    public void markAsPaid(int violationId, LocalDate paymentDate) throws SQLException {
        String sql = "UPDATE Violation SET status = 'Paid', payment_date = ? WHERE violation_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(paymentDate));
            pstmt.setInt(2, violationId);
            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException("No violation found with ID: " + violationId);
            }
        } catch (SQLException e) {
            System.err.println("Error marking violation as paid: " + e.getMessage());
            throw e;
        }
    }

    public void updateViolationStatus(int violationId, String status, LocalDate paymentDate) throws SQLException {
        String sql = "UPDATE Violation SET status = ?, payment_date = ? WHERE violation_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setDate(2, paymentDate != null ? Date.valueOf(paymentDate) : null);
            pstmt.setInt(3, violationId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating violation status: " + e.getMessage());
            throw e;
        }
    }

    public List<PoliceReport> getPoliceReportsByVehicle(int vehicleId) throws SQLException {
        List<PoliceReport> reports = new ArrayList<>();
        String sql = "SELECT * FROM PoliceReport WHERE vehicle_id = ? ORDER BY report_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                PoliceReport report = new PoliceReport(
                        rs.getInt("report_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("report_date").toLocalDate(),
                        rs.getString("report_type"),
                        rs.getString("description"),
                        rs.getString("officer_name"),
                        rs.getString("officer_badge"),
                        rs.getString("location"),
                        rs.getString("status")
                );
                reports.add(report);
            }
        } catch (SQLException e) {
            System.err.println("Error getting police reports by vehicle: " + e.getMessage());
            throw e;
        }
        return reports;
    }

    public List<Violation> getUnpaidViolations() throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT * FROM Violation WHERE status = 'Unpaid' ORDER BY violation_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Violation violation = new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date").toLocalDate(),
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status"),
                        rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null,
                        rs.getString("issuing_officer")
                );
                violations.add(violation);
            }
        } catch (SQLException e) {
            System.err.println("Error getting unpaid violations: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    public double getTotalUnpaidFineAmount() throws SQLException {
        String sql = "SELECT COALESCE(SUM(fine_amount), 0) FROM Violation WHERE status = 'Unpaid'";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total unpaid fine amount: " + e.getMessage());
            throw e;
        }
        return 0.0;
    }

    public double getTotalFineAmount() throws SQLException {
        String sql = "SELECT COALESCE(SUM(fine_amount), 0) FROM Violation";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total fine amount: " + e.getMessage());
            throw e;
        }
        return 0.0;
    }
}