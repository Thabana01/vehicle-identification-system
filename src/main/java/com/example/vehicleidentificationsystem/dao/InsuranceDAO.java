package com.example.vehicleidentificationsystem.dao;

import com.example.vehicleidentificationsystem.model.Insurance;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InsuranceDAO {

    public void addInsurance(Insurance insurance) throws SQLException {
        String sql = "INSERT INTO Insurance (vehicle_id, policy_number, provider, start_date, end_date, premium, status, coverage) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, insurance.getVehicleId());
            pstmt.setString(2, insurance.getPolicyNumber());
            pstmt.setString(3, insurance.getProvider());
            pstmt.setDate(4, Date.valueOf(insurance.getStartDate()));
            pstmt.setDate(5, Date.valueOf(insurance.getEndDate()));
            pstmt.setDouble(6, insurance.getPremium());
            pstmt.setString(7, insurance.getStatus());
            pstmt.setString(8, insurance.getCoverage());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                insurance.setInsuranceId(rs.getInt(1));
            }
            rs.close();
        }
    }

    public List<Insurance> getAllInsurance() throws SQLException {
        List<Insurance> insurances = new ArrayList<>();
        String sql = "SELECT i.*, v.registration_number as vehicle_reg FROM Insurance i LEFT JOIN Vehicle v ON i.vehicle_id = v.vehicle_id ORDER BY i.end_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Insurance insurance = new Insurance(
                        rs.getInt("insurance_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("policy_number"),
                        rs.getString("provider"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getDouble("premium"),
                        rs.getString("status"),
                        rs.getString("coverage")
                );
                insurance.setVehicleRegNumber(rs.getString("vehicle_reg"));
                insurances.add(insurance);
            }
        }
        return insurances;
    }

    public List<Insurance> getInsuranceByVehicle(int vehicleId) throws SQLException {
        List<Insurance> insurances = new ArrayList<>();
        String sql = "SELECT i.*, v.registration_number as vehicle_reg FROM Insurance i LEFT JOIN Vehicle v ON i.vehicle_id = v.vehicle_id WHERE i.vehicle_id = ? ORDER BY i.end_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Insurance insurance = new Insurance(
                        rs.getInt("insurance_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("policy_number"),
                        rs.getString("provider"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getDouble("premium"),
                        rs.getString("status"),
                        rs.getString("coverage")
                );
                insurance.setVehicleRegNumber(rs.getString("vehicle_reg"));
                insurances.add(insurance);
            }
        }
        return insurances;
    }

    public List<Insurance> getExpiredInsurance() throws SQLException {
        List<Insurance> insurances = new ArrayList<>();
        String sql = "SELECT i.*, v.registration_number as vehicle_reg FROM Insurance i LEFT JOIN Vehicle v ON i.vehicle_id = v.vehicle_id WHERE i.end_date < CURRENT_DATE ORDER BY i.end_date ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Insurance insurance = new Insurance(
                        rs.getInt("insurance_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("policy_number"),
                        rs.getString("provider"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getDouble("premium"),
                        rs.getString("status"),
                        rs.getString("coverage")
                );
                insurance.setVehicleRegNumber(rs.getString("vehicle_reg"));
                insurances.add(insurance);
            }
        }
        return insurances;
    }

    public List<Insurance> getActiveInsurance() throws SQLException {
        List<Insurance> insurances = new ArrayList<>();
        String sql = "SELECT i.*, v.registration_number as vehicle_reg FROM Insurance i LEFT JOIN Vehicle v ON i.vehicle_id = v.vehicle_id WHERE i.end_date >= CURRENT_DATE AND i.status = 'ACTIVE' ORDER BY i.end_date ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Insurance insurance = new Insurance(
                        rs.getInt("insurance_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("policy_number"),
                        rs.getString("provider"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getDouble("premium"),
                        rs.getString("status"),
                        rs.getString("coverage")
                );
                insurance.setVehicleRegNumber(rs.getString("vehicle_reg"));
                insurances.add(insurance);
            }
        }
        return insurances;
    }

    public void updateInsurance(Insurance insurance) throws SQLException {
        String sql = "UPDATE Insurance SET policy_number = ?, provider = ?, start_date = ?, end_date = ?, premium = ?, status = ?, coverage = ? WHERE insurance_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, insurance.getPolicyNumber());
            pstmt.setString(2, insurance.getProvider());
            pstmt.setDate(3, Date.valueOf(insurance.getStartDate()));
            pstmt.setDate(4, Date.valueOf(insurance.getEndDate()));
            pstmt.setDouble(5, insurance.getPremium());
            pstmt.setString(6, insurance.getStatus());
            pstmt.setString(7, insurance.getCoverage());
            pstmt.setInt(8, insurance.getInsuranceId());
            pstmt.executeUpdate();
        }
    }

    public void deleteInsurance(int insuranceId) throws SQLException {
        String sql = "DELETE FROM Insurance WHERE insurance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, insuranceId);
            pstmt.executeUpdate();
        }
    }
}