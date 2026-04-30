package com.example.vehicleidentificationsystem.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Update these with your PostgreSQL credentials
    private static final String URL = "jdbc:postgresql://localhost:5432/vehicle_identification_system";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456"; // Change this to your actual password

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connected successfully!");
            } catch (ClassNotFoundException e) {
                System.err.println("PostgreSQL JDBC Driver not found!");
                e.printStackTrace();
                throw new SQLException("Driver not found", e);
            } catch (SQLException e) {
                System.err.println("Connection failed! Check your database credentials.");
                e.printStackTrace();
                throw e;
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            boolean isValid = conn != null && !conn.isClosed();
            if (isValid) {
                System.out.println("Database connection test successful!");
            }
            return isValid;
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public static void reconnect() throws SQLException {
        closeConnection();
        connection = getConnection();
    }

    public static String getConnectionInfo() {
        return "URL: " + URL + ", User: " + USER;
    }
}