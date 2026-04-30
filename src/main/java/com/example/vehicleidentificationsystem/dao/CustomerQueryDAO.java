package com.example.vehicleidentificationsystem.dao;

import com.example.vehicleidentificationsystem.model.CustomerQuery;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerQueryDAO {

    public void addQuery(CustomerQuery query) throws SQLException {
        String sql = "INSERT INTO CustomerQuery (customer_id, vehicle_id, query_date, query_text, response_text, responded_by, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            System.out.println("Adding query with customer_id: " + query.getCustomerId());
            System.out.println("Adding query with vehicle_id: " + query.getVehicleId());

            pstmt.setInt(1, query.getCustomerId());
            pstmt.setInt(2, query.getVehicleId());
            pstmt.setDate(3, Date.valueOf(query.getQueryDate()));
            pstmt.setString(4, query.getQueryText());
            pstmt.setString(5, query.getResponseText());
            pstmt.setInt(6, query.getRespondedBy());
            pstmt.setString(7, query.getStatus());

            int affectedRows = pstmt.executeUpdate();
            System.out.println("Rows affected: " + affectedRows);

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                query.setQueryId(rs.getInt(1));
                System.out.println("Generated query ID: " + query.getQueryId());
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("Error adding query: " + e.getMessage());
            throw e;
        }
    }

    public List<CustomerQuery> getAllQueries() throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg FROM CustomerQuery q LEFT JOIN Customer c ON q.customer_id = c.customer_id LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id ORDER BY q.query_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CustomerQuery query = new CustomerQuery(
                        rs.getInt("query_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("query_date").toLocalDate(),
                        rs.getString("query_text"),
                        rs.getString("response_text"),
                        rs.getInt("responded_by"),
                        rs.getString("status")
                );
                query.setCustomerName(rs.getString("customer_name"));
                query.setVehicleRegNumber(rs.getString("vehicle_reg"));
                queries.add(query);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all queries: " + e.getMessage());
            throw e;
        }
        return queries;
    }

    public List<CustomerQuery> getPendingQueries() throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg FROM CustomerQuery q LEFT JOIN Customer c ON q.customer_id = c.customer_id LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id WHERE q.status = 'PENDING' ORDER BY q.query_date ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CustomerQuery query = new CustomerQuery(
                        rs.getInt("query_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("query_date").toLocalDate(),
                        rs.getString("query_text"),
                        rs.getString("response_text"),
                        rs.getInt("responded_by"),
                        rs.getString("status")
                );
                query.setCustomerName(rs.getString("customer_name"));
                query.setVehicleRegNumber(rs.getString("vehicle_reg"));
                queries.add(query);
            }
        } catch (SQLException e) {
            System.err.println("Error getting pending queries: " + e.getMessage());
            throw e;
        }
        return queries;
    }

    public void respondToQuery(int queryId, String response, int respondedBy) throws SQLException {
        String sql = "UPDATE CustomerQuery SET response_text = ?, responded_by = ?, status = 'RESOLVED' WHERE query_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, respondedBy);
            pstmt.setInt(3, queryId);
            int rowsUpdated = pstmt.executeUpdate();
            System.out.println("Response sent, rows updated: " + rowsUpdated);
        } catch (SQLException e) {
            System.err.println("Error responding to query: " + e.getMessage());
            throw e;
        }
    }

    // ==================== DELETE QUERY METHOD ====================

    public void deleteQuery(int queryId) throws SQLException {
        // First check if query exists
        String checkSql = "SELECT COUNT(*) FROM CustomerQuery WHERE query_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, queryId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                throw new SQLException("Query with ID " + queryId + " does not exist.");
            }
        }

        // Delete the query
        String sql = "DELETE FROM CustomerQuery WHERE query_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, queryId);
            int rowsDeleted = pstmt.executeUpdate();
            System.out.println("Query deleted, rows affected: " + rowsDeleted);

            if (rowsDeleted == 0) {
                throw new SQLException("Deleting query failed, no rows affected.");
            }
        } catch (SQLException e) {
            System.err.println("Error deleting query: " + e.getMessage());
            throw e;
        }
    }

    public List<CustomerQuery> searchQueries(String searchTerm) throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg FROM CustomerQuery q LEFT JOIN Customer c ON q.customer_id = c.customer_id LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id WHERE q.query_text ILIKE ? OR q.response_text ILIKE ? OR c.name ILIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                CustomerQuery query = new CustomerQuery(
                        rs.getInt("query_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("query_date").toLocalDate(),
                        rs.getString("query_text"),
                        rs.getString("response_text"),
                        rs.getInt("responded_by"),
                        rs.getString("status")
                );
                query.setCustomerName(rs.getString("customer_name"));
                query.setVehicleRegNumber(rs.getString("vehicle_reg"));
                queries.add(query);
            }
        } catch (SQLException e) {
            System.err.println("Error searching queries: " + e.getMessage());
            throw e;
        }
        return queries;
    }

    public int getPendingQueryCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CustomerQuery WHERE status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting pending query count: " + e.getMessage());
            throw e;
        }
        return 0;
    }

    public int getResolvedQueryCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CustomerQuery WHERE status = 'RESOLVED'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting resolved query count: " + e.getMessage());
            throw e;
        }
        return 0;
    }

    public int getTotalQueryCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CustomerQuery";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total query count: " + e.getMessage());
            throw e;
        }
        return 0;
    }
}