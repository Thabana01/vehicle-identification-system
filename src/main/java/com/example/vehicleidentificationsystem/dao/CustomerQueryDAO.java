package com.example.vehicleidentificationsystem.dao;

import com.example.vehicleidentificationsystem.model.CustomerQuery;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerQueryDAO {

    // CREATE - Submit a new query
    public void addQuery(CustomerQuery query) throws SQLException {
        String sql = "INSERT INTO CustomerQuery (customer_id, vehicle_id, query_date, query_text, response_text, responded_by, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, query.getCustomerId());
            pstmt.setInt(2, query.getVehicleId());
            pstmt.setDate(3, Date.valueOf(query.getQueryDate()));
            pstmt.setString(4, query.getQueryText());
            pstmt.setString(5, query.getResponseText());
            pstmt.setInt(6, query.getRespondedBy());
            pstmt.setString(7, query.getStatus());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                query.setQueryId(rs.getInt(1));
            }
        }
    }

    // READ - Get all queries
    public List<CustomerQuery> getAllQueries() throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg " +
                "FROM CustomerQuery q " +
                "LEFT JOIN Customer c ON q.customer_id = c.customer_id " +
                "LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id " +
                "ORDER BY q.query_date DESC";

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
        }
        return queries;
    }

    // READ - Get query by ID
    public CustomerQuery getQueryById(int queryId) throws SQLException {
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg " +
                "FROM CustomerQuery q " +
                "LEFT JOIN Customer c ON q.customer_id = c.customer_id " +
                "LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id " +
                "WHERE q.query_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, queryId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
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
                return query;
            }
        }
        return null;
    }

    // READ - Get pending queries
    public List<CustomerQuery> getPendingQueries() throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg " +
                "FROM CustomerQuery q " +
                "LEFT JOIN Customer c ON q.customer_id = c.customer_id " +
                "LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id " +
                "WHERE q.status = 'PENDING' ORDER BY q.query_date ASC";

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
        }
        return queries;
    }

    // READ - Get resolved queries
    public List<CustomerQuery> getResolvedQueries() throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg " +
                "FROM CustomerQuery q " +
                "LEFT JOIN Customer c ON q.customer_id = c.customer_id " +
                "LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id " +
                "WHERE q.status = 'RESOLVED' ORDER BY q.query_date DESC";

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
        }
        return queries;
    }

    // READ - Get queries by customer
    public List<CustomerQuery> getQueriesByCustomer(int customerId) throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg " +
                "FROM CustomerQuery q " +
                "LEFT JOIN Customer c ON q.customer_id = c.customer_id " +
                "LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id " +
                "WHERE q.customer_id = ? ORDER BY q.query_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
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
        }
        return queries;
    }

    // UPDATE - Respond to a query
    public void respondToQuery(int queryId, String response, int adminId) throws SQLException {
        String sql = "UPDATE CustomerQuery SET response_text = ?, responded_by = ?, status = 'RESOLVED' WHERE query_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setInt(2, adminId);
            pstmt.setInt(3, queryId);
            pstmt.executeUpdate();
        }
    }

    // UPDATE - Edit query text
    public void updateQueryText(int queryId, String newQueryText) throws SQLException {
        String sql = "UPDATE CustomerQuery SET query_text = ? WHERE query_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newQueryText);
            pstmt.setInt(2, queryId);
            pstmt.executeUpdate();
        }
    }

    // UPDATE - Mark as pending again
    public void reopenQuery(int queryId) throws SQLException {
        String sql = "UPDATE CustomerQuery SET status = 'PENDING', response_text = NULL, responded_by = NULL WHERE query_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, queryId);
            pstmt.executeUpdate();
        }
    }

    // DELETE - Delete a query
    public void deleteQuery(int queryId) throws SQLException {
        String sql = "DELETE FROM CustomerQuery WHERE query_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, queryId);
            pstmt.executeUpdate();
        }
    }

    // DELETE - Delete all resolved queries older than date
    public int deleteOldResolvedQueries(LocalDate beforeDate) throws SQLException {
        String sql = "DELETE FROM CustomerQuery WHERE status = 'RESOLVED' AND query_date < ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(beforeDate));
            return pstmt.executeUpdate();
        }
    }

    // Search queries
    public List<CustomerQuery> searchQueries(String searchTerm) throws SQLException {
        List<CustomerQuery> queries = new ArrayList<>();
        String sql = "SELECT q.*, c.name as customer_name, v.registration_number as vehicle_reg " +
                "FROM CustomerQuery q " +
                "LEFT JOIN Customer c ON q.customer_id = c.customer_id " +
                "LEFT JOIN Vehicle v ON q.vehicle_id = v.vehicle_id " +
                "WHERE q.query_text ILIKE ? OR c.name ILIKE ? OR v.registration_number ILIKE ?";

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
        }
        return queries;
    }

    // Get counts
    public int getPendingQueryCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CustomerQuery WHERE status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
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
        }
        return 0;
    }
}