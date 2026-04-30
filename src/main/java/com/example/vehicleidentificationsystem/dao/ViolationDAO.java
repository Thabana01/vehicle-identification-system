package com.example.vehicleidentificationsystem.dao;

import com.example.vehicleidentificationsystem.model.Violation;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ViolationDAO extends BaseDAO<Violation> {

    @Override
    public void add(Violation violation) throws SQLException {
        String sql = "INSERT INTO Violation (vehicle_id, violation_date, violation_type, fine_amount, status, payment_date, issuing_officer) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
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

    @Override
    public Violation getById(int id) throws SQLException {
        String sql = "SELECT v.*, vh.registration_number FROM Violation v LEFT JOIN Vehicle vh ON v.vehicle_id = vh.vehicle_id WHERE v.violation_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractViolationFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting violation by ID: " + e.getMessage());
            throw e;
        }
        return null;
    }

    @Override
    public List<Violation> getAll() throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number FROM Violation v LEFT JOIN Vehicle vh ON v.vehicle_id = vh.vehicle_id ORDER BY v.violation_date DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                violations.add(extractViolationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all violations: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    public List<Violation> getViolationsByVehicle(int vehicleId) throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number FROM Violation v LEFT JOIN Vehicle vh ON v.vehicle_id = vh.vehicle_id WHERE v.vehicle_id = ? ORDER BY v.violation_date DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                violations.add(extractViolationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting violations by vehicle: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    public List<Violation> getViolationsByStatus(String status) throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number FROM Violation v LEFT JOIN Vehicle vh ON v.vehicle_id = vh.vehicle_id WHERE v.status = ? ORDER BY v.violation_date DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                violations.add(extractViolationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting violations by status: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    public List<Violation> getUnpaidViolations() throws SQLException {
        return getViolationsByStatus("Unpaid");
    }

    public List<Violation> getPaidViolations() throws SQLException {
        return getViolationsByStatus("Paid");
    }

    public List<Violation> getViolationsByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number FROM Violation v LEFT JOIN Vehicle vh ON v.vehicle_id = vh.vehicle_id WHERE v.violation_date BETWEEN ? AND ? ORDER BY v.violation_date DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                violations.add(extractViolationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting violations by date range: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    public List<Violation> getViolationsByType(String violationType) throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number FROM Violation v LEFT JOIN Vehicle vh ON v.vehicle_id = vh.vehicle_id WHERE v.violation_type = ? ORDER BY v.violation_date DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, violationType);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                violations.add(extractViolationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting violations by type: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    @Override
    public void update(Violation violation) throws SQLException {
        String sql = "UPDATE Violation SET violation_date = ?, violation_type = ?, fine_amount = ?, status = ?, payment_date = ?, issuing_officer = ? WHERE violation_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(violation.getViolationDate()));
            pstmt.setString(2, violation.getViolationType());
            pstmt.setDouble(3, violation.getFineAmount());
            pstmt.setString(4, violation.getStatus());
            pstmt.setDate(5, violation.getPaymentDate() != null ? Date.valueOf(violation.getPaymentDate()) : null);
            pstmt.setString(6, violation.getIssuingOfficer());
            pstmt.setInt(7, violation.getViolationId());

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated == 0) {
                throw new SQLException("Updating violation failed, no rows affected.");
            }
        } catch (SQLException e) {
            System.err.println("Error updating violation: " + e.getMessage());
            throw e;
        }
    }

    public void markAsPaid(int violationId, LocalDate paymentDate) throws SQLException {
        String sql = "UPDATE Violation SET status = 'Paid', payment_date = ? WHERE violation_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(paymentDate));
            pstmt.setInt(2, violationId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error marking violation as paid: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM Violation WHERE violation_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, id);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                throw new SQLException("Violation with ID " + id + " does not exist.");
            }
        }

        String sql = "DELETE FROM Violation WHERE violation_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            if (rowsDeleted == 0) {
                throw new SQLException("Deleting violation failed, no rows affected.");
            }
        } catch (SQLException e) {
            System.err.println("Error deleting violation: " + e.getMessage());
            throw e;
        }
    }

    public double getTotalFineAmount() throws SQLException {
        String sql = "SELECT COALESCE(SUM(fine_amount), 0) FROM Violation";
        try (Connection conn = getConnection();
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

    public double getTotalUnpaidFineAmount() throws SQLException {
        String sql = "SELECT COALESCE(SUM(fine_amount), 0) FROM Violation WHERE status = 'Unpaid'";
        try (Connection conn = getConnection();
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

    public int getViolationCountByType(String violationType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Violation WHERE violation_type = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, violationType);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting violation count by type: " + e.getMessage());
            throw e;
        }
        return 0;
    }

    public List<Violation> searchViolations(String searchTerm) throws SQLException {
        List<Violation> violations = new ArrayList<>();
        String sql = "SELECT v.*, vh.registration_number FROM Violation v LEFT JOIN Vehicle vh ON v.vehicle_id = vh.vehicle_id WHERE v.violation_type ILIKE ? OR v.issuing_officer ILIKE ? OR vh.registration_number ILIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                violations.add(extractViolationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching violations: " + e.getMessage());
            throw e;
        }
        return violations;
    }

    private Violation extractViolationFromResultSet(ResultSet rs) throws SQLException {
        Violation violation = new Violation();
        violation.setViolationId(rs.getInt("violation_id"));
        violation.setVehicleId(rs.getInt("vehicle_id"));
        violation.setViolationDate(rs.getDate("violation_date").toLocalDate());
        violation.setViolationType(rs.getString("violation_type"));
        violation.setFineAmount(rs.getDouble("fine_amount"));
        violation.setStatus(rs.getString("status"));
        violation.setPaymentDate(rs.getDate("payment_date") != null ? rs.getDate("payment_date").toLocalDate() : null);
        violation.setIssuingOfficer(rs.getString("issuing_officer"));
        return violation;
    }
}