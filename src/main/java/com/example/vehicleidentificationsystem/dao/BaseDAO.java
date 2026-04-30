package com.example.vehicleidentificationsystem.dao;



import java.sql.*;
import java.util.List;

public abstract class BaseDAO<T> {

    protected Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    // Abstract methods for inheritance and polymorphism
    public abstract void add(T entity) throws SQLException;
    public abstract T getById(int id) throws SQLException;
    public abstract List<T> getAll() throws SQLException;
    public abstract void update(T entity) throws SQLException;
    public abstract void delete(int id) throws SQLException;

    // Common method for all DAOs
    protected void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }

    protected void closeResources(Statement stmt, Connection conn) {
        closeResources(null, stmt, conn);
    }

    // Get count of records
    public int getCount(String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // Check if record exists
    public boolean exists(String tableName, String columnName, Object value) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName + " WHERE " + columnName + " = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setObject(1, value);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }
}