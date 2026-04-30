package com.example.vehicleidentificationsystem.model;

import java.sql.Timestamp;

public class User {

    // Role Constants
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_POLICE = "POLICE";
    public static final String ROLE_WORKSHOP = "WORKSHOP";
    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_USER = "USER";

    // Permission Constants
    public static final String PERMISSION_VIEW_ALL = "VIEW_ALL";
    public static final String PERMISSION_EDIT_ALL = "EDIT_ALL";
    public static final String PERMISSION_DELETE_ALL = "DELETE_ALL";
    public static final String PERMISSION_MANAGE_USERS = "MANAGE_USERS";
    public static final String PERMISSION_VIEW_REPORTS = "VIEW_REPORTS";
    public static final String PERMISSION_GENERATE_REPORTS = "GENERATE_REPORTS";
    public static final String PERMISSION_MANAGE_VEHICLES = "MANAGE_VEHICLES";
    public static final String PERMISSION_MANAGE_CUSTOMERS = "MANAGE_CUSTOMERS";
    public static final String PERMISSION_MANAGE_VIOLATIONS = "MANAGE_VIOLATIONS";
    public static final String PERMISSION_MANAGE_SERVICES = "MANAGE_SERVICES";
    public static final String PERMISSION_MANAGE_INSURANCE = "MANAGE_INSURANCE";
    public static final String PERMISSION_MANAGE_QUERIES = "MANAGE_QUERIES";
    public static final String PERMISSION_VIEW_OWN = "VIEW_OWN";
    public static final String PERMISSION_EDIT_OWN = "EDIT_OWN";

    private int userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String status;
    private Timestamp createdDate;

    // Constructors
    public User() {}

    public User(int userId, String username, String password, String fullName,
                String email, String phone, String role, String status) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.status = status;
    }

    // Role Check Methods
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public boolean isPolice() {
        return ROLE_POLICE.equals(role);
    }

    public boolean isWorkshop() {
        return ROLE_WORKSHOP.equals(role);
    }

    public boolean isCustomer() {
        return ROLE_CUSTOMER.equals(role);
    }

    public boolean isUser() {
        return ROLE_USER.equals(role);
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    // Permission Check Methods
    public boolean hasPermission(String permission) {
        if (!isActive()) return false;

        switch (role) {
            case ROLE_ADMIN:
                return true; // Admin has all permissions

            case ROLE_POLICE:
                return permission.equals(PERMISSION_VIEW_REPORTS) ||
                        permission.equals(PERMISSION_GENERATE_REPORTS) ||
                        permission.equals(PERMISSION_MANAGE_VIOLATIONS) ||
                        permission.equals(PERMISSION_VIEW_ALL);

            case ROLE_WORKSHOP:
                return permission.equals(PERMISSION_MANAGE_SERVICES) ||
                        permission.equals(PERMISSION_VIEW_REPORTS) ||
                        permission.equals(PERMISSION_VIEW_ALL);

            case ROLE_CUSTOMER:
                return permission.equals(PERMISSION_VIEW_OWN) ||
                        permission.equals(PERMISSION_EDIT_OWN) ||
                        permission.equals(PERMISSION_MANAGE_QUERIES);

            default:
                return permission.equals(PERMISSION_VIEW_OWN);
        }
    }

    // Module Access Methods
    public boolean canAccessVehicles() {
        return isAdmin();
    }

    public boolean canAccessCustomers() {
        return isAdmin() || isCustomer();
    }

    public boolean canAccessPolice() {
        return isAdmin() || isPolice();
    }

    public boolean canAccessWorkshop() {
        return isAdmin() || isWorkshop();
    }

    public boolean canAccessInsurance() {
        return isAdmin();
    }

    public boolean canAccessQueries() {
        return isAdmin() || isCustomer();
    }

    public boolean canAccessReports() {
        return isAdmin() || isPolice() || isWorkshop();
    }

    public boolean canEditData() {
        return isAdmin() || isPolice() || isWorkshop();
    }

    public boolean canDeleteData() {
        return isAdmin();
    }

    // Get Role Display Name (No emojis)
    public String getRoleDisplayName() {
        switch (role) {
            case ROLE_ADMIN: return "Administrator";
            case ROLE_POLICE: return "Police Officer";
            case ROLE_WORKSHOP: return "Workshop Manager";
            case ROLE_CUSTOMER: return "Customer";
            default: return "User";
        }
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return fullName + " (" + getRoleDisplayName() + ")";
    }
}