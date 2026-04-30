package com.example.vehicleidentificationsystem.dao;

import com.example.vehicleidentificationsystem.model.ServiceRecord;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkshopDAO {

    public void addServiceRecord(ServiceRecord record) throws SQLException {
        String sql = "INSERT INTO ServiceRecord (vehicle_id, service_date, service_type, description, cost, workshop_name, mechanic_name, next_service_date, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, record.getVehicleId());
            pstmt.setDate(2, Date.valueOf(record.getServiceDate()));
            pstmt.setString(3, record.getServiceType());
            pstmt.setString(4, record.getDescription());
            pstmt.setDouble(5, record.getCost());
            pstmt.setString(6, record.getWorkshopName());
            pstmt.setString(7, record.getMechanicName());
            pstmt.setDate(8, record.getNextServiceDate() != null ? Date.valueOf(record.getNextServiceDate()) : null);
            pstmt.setString(9, record.getStatus());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                record.setServiceId(rs.getInt(1));
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("Error adding service record: " + e.getMessage());
            throw e;
        }
    }

    public List<ServiceRecord> getServiceHistoryByVehicle(int vehicleId) throws SQLException {
        List<ServiceRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM ServiceRecord WHERE vehicle_id = ? ORDER BY service_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ServiceRecord record = new ServiceRecord(
                        rs.getInt("service_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("service_date").toLocalDate(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getDouble("cost"),
                        rs.getString("workshop_name"),
                        rs.getString("mechanic_name"),
                        rs.getDate("next_service_date") != null ? rs.getDate("next_service_date").toLocalDate() : null,
                        rs.getString("status")
                );
                records.add(record);
            }
        } catch (SQLException e) {
            System.err.println("Error getting service history: " + e.getMessage());
            throw e;
        }
        return records;
    }

    public List<ServiceRecord> getAllServiceRecords() throws SQLException {
        List<ServiceRecord> records = new ArrayList<>();
        String sql = "SELECT s.*, v.registration_number FROM ServiceRecord s JOIN Vehicle v ON s.vehicle_id = v.vehicle_id ORDER BY s.service_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ServiceRecord record = new ServiceRecord(
                        rs.getInt("service_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("service_date").toLocalDate(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getDouble("cost"),
                        rs.getString("workshop_name"),
                        rs.getString("mechanic_name"),
                        rs.getDate("next_service_date") != null ? rs.getDate("next_service_date").toLocalDate() : null,
                        rs.getString("status")
                );
                records.add(record);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all service records: " + e.getMessage());
            throw e;
        }
        return records;
    }

    public void updateServiceRecord(ServiceRecord record) throws SQLException {
        String sql = "UPDATE ServiceRecord SET service_date = ?, service_type = ?, description = ?, cost = ?, workshop_name = ?, mechanic_name = ?, next_service_date = ?, status = ? WHERE service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(record.getServiceDate()));
            pstmt.setString(2, record.getServiceType());
            pstmt.setString(3, record.getDescription());
            pstmt.setDouble(4, record.getCost());
            pstmt.setString(5, record.getWorkshopName());
            pstmt.setString(6, record.getMechanicName());
            pstmt.setDate(7, record.getNextServiceDate() != null ? Date.valueOf(record.getNextServiceDate()) : null);
            pstmt.setString(8, record.getStatus());
            pstmt.setInt(9, record.getServiceId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating service record: " + e.getMessage());
            throw e;
        }
    }

    public void deleteServiceRecord(int serviceId) throws SQLException {
        String sql = "DELETE FROM ServiceRecord WHERE service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, serviceId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting service record: " + e.getMessage());
            throw e;
        }
    }
}