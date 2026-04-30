package com.example.vehicleidentificationsystem.dao;

import com.example.vehicleidentificationsystem.model.Vehicle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public void addVehicle(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO Vehicle (registration_number, make, model, year, color, engine_number, chassis_number, owner_id, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, vehicle.getRegistrationNumber());
            pstmt.setString(2, vehicle.getMake());
            pstmt.setString(3, vehicle.getModel());
            pstmt.setInt(4, vehicle.getYear());
            pstmt.setString(5, vehicle.getColor());
            pstmt.setString(6, vehicle.getEngineNumber());
            pstmt.setString(7, vehicle.getChassisNumber());
            pstmt.setInt(8, vehicle.getOwnerId());
            pstmt.setString(9, vehicle.getStatus());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                vehicle.setVehicleId(rs.getInt(1));
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("Error adding vehicle: " + e.getMessage());
            throw e;
        }
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.*, c.name as owner_name FROM Vehicle v LEFT JOIN Customer c ON v.owner_id = c.customer_id ORDER BY v.vehicle_id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Vehicle vehicle = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("color"),
                        rs.getString("engine_number"),
                        rs.getString("chassis_number"),
                        rs.getInt("owner_id"),
                        rs.getString("status")
                );
                vehicle.setOwnerName(rs.getString("owner_name"));
                vehicles.add(vehicle);
            }
        } catch (SQLException e) {
            System.err.println("Error getting vehicles: " + e.getMessage());
            throw e;
        }
        return vehicles;
    }

    public Vehicle getVehicleByRegistration(String registrationNumber) throws SQLException {
        String sql = "SELECT v.*, c.name as owner_name FROM Vehicle v LEFT JOIN Customer c ON v.owner_id = c.customer_id WHERE v.registration_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, registrationNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Vehicle vehicle = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("color"),
                        rs.getString("engine_number"),
                        rs.getString("chassis_number"),
                        rs.getInt("owner_id"),
                        rs.getString("status")
                );
                vehicle.setOwnerName(rs.getString("owner_name"));
                return vehicle;
            }
        } catch (SQLException e) {
            System.err.println("Error getting vehicle by registration: " + e.getMessage());
            throw e;
        }
        return null;
    }

    public void updateVehicle(Vehicle vehicle) throws SQLException {
        String sql = "UPDATE Vehicle SET make = ?, model = ?, year = ?, color = ?, status = ? WHERE vehicle_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicle.getMake());
            pstmt.setString(2, vehicle.getModel());
            pstmt.setInt(3, vehicle.getYear());
            pstmt.setString(4, vehicle.getColor());
            pstmt.setString(5, vehicle.getStatus());
            pstmt.setInt(6, vehicle.getVehicleId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating vehicle: " + e.getMessage());
            throw e;
        }
    }

    public void deleteVehicle(int vehicleId) throws SQLException {
        String sql = "DELETE FROM Vehicle WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting vehicle: " + e.getMessage());
            throw e;
        }
    }

    public List<Vehicle> searchVehicles(String searchTerm) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.*, c.name as owner_name FROM Vehicle v LEFT JOIN Customer c ON v.owner_id = c.customer_id WHERE v.registration_number ILIKE ? OR v.make ILIKE ? OR v.model ILIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vehicle vehicle = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("color"),
                        rs.getString("engine_number"),
                        rs.getString("chassis_number"),
                        rs.getInt("owner_id"),
                        rs.getString("status")
                );
                vehicle.setOwnerName(rs.getString("owner_name"));
                vehicles.add(vehicle);
            }
        } catch (SQLException e) {
            System.err.println("Error searching vehicles: " + e.getMessage());
            throw e;
        }
        return vehicles;
    }

    public List<Vehicle> getVehiclesByStatus(String status) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT v.*, c.name as owner_name FROM Vehicle v LEFT JOIN Customer c ON v.owner_id = c.customer_id WHERE v.status = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vehicle vehicle = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("color"),
                        rs.getString("engine_number"),
                        rs.getString("chassis_number"),
                        rs.getInt("owner_id"),
                        rs.getString("status")
                );
                vehicle.setOwnerName(rs.getString("owner_name"));
                vehicles.add(vehicle);
            }
        } catch (SQLException e) {
            System.err.println("Error getting vehicles by status: " + e.getMessage());
            throw e;
        }
        return vehicles;
    }

    public int getTotalVehicleCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Vehicle";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting vehicle count: " + e.getMessage());
            throw e;
        }
        return 0;
    }
}