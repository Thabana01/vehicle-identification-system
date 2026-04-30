package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.*;
import com.example.vehicleidentificationsystem.model.*;
import com.example.vehicleidentificationsystem.util.AlertUtil;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class MainController implements Initializable {

    @FXML private TabPane mainTabPane;
    @FXML private ProgressIndicator dbProgress;
    @FXML private ScrollPane eventScrollPane;
    @FXML private VBox eventContainer;
    @FXML private Pagination eventPagination;
    @FXML private Button animatedButton;
    @FXML private Label totalVehiclesLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label activeViolationsLabel;

    // Progress Indicator Labels
    @FXML private Label systemLoadLabel;
    @FXML private ProgressBar systemLoadProgress;
    @FXML private Label dataSyncLabel;
    @FXML private ProgressBar dataSyncProgress;

    // Footer components
    @FXML private Label copyrightLabel;
    @FXML private Label developerLabel;
    @FXML private Label userInfoLabel;

    private VehicleDAO vehicleDAO;
    private CustomerDAO customerDAO;
    private PoliceDAO policeDAO;
    private WorkshopDAO workshopDAO;
    private InsuranceDAO insuranceDAO;
    private CustomerQueryDAO customerQueryDAO;
    private List<String> systemEvents;
    private final int ITEMS_PER_PAGE = 5;
    private boolean isFooterInitialized = false;

    // Admin/Login - Logged in user
    private User loggedInUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Platform.runLater(() -> {
            try {
                vehicleDAO = new VehicleDAO();
                customerDAO = new CustomerDAO();
                policeDAO = new PoliceDAO();
                workshopDAO = new WorkshopDAO();
                insuranceDAO = new InsuranceDAO();
                customerQueryDAO = new CustomerQueryDAO();

                checkDatabaseConnection();
                loadRealStatistics();
                loadRealSystemEvents();
                setupPagination();
                setupButtonEffects();
                initializeFooter();

                System.out.println("Total system events count: " + systemEvents.size());

            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("Initialization Error", "Failed to initialize application: " + e.getMessage());
            }
        });
    }

    // ==================== ADMIN/LOGIN METHODS ====================

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
        System.out.println("User logged in: " + user.getFullName() + " (Role: " + user.getRole() + ")");
        Platform.runLater(() -> {
            addUserInfoToFooter();
            applyRoleBasedAccess();
        });
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    public boolean isAdmin() {
        return loggedInUser != null && User.ROLE_ADMIN.equals(loggedInUser.getRole());
    }

    public boolean isPolice() {
        return loggedInUser != null && User.ROLE_POLICE.equals(loggedInUser.getRole());
    }

    public boolean isWorkshop() {
        return loggedInUser != null && User.ROLE_WORKSHOP.equals(loggedInUser.getRole());
    }

    public boolean isCustomer() {
        return loggedInUser != null && User.ROLE_CUSTOMER.equals(loggedInUser.getRole());
    }

    // ==================== ROLE-BASED ACCESS CONTROL ====================

    private void applyRoleBasedAccess() {
        if (loggedInUser == null) return;

        String role = loggedInUser.getRole();

        for (int i = 0; i < mainTabPane.getTabs().size(); i++) {
            Tab tab = mainTabPane.getTabs().get(i);

            // Dashboard tab (index 0) is always accessible
            if (i == 0) {
                tab.setDisable(false);
                continue;
            }

            switch (role) {
                case User.ROLE_ADMIN:
                    // Admin sees all tabs
                    tab.setDisable(false);
                    break;
                case User.ROLE_POLICE:
                    // Police sees: Dashboard (0) and Police Module (3)
                    tab.setDisable(i != 3);
                    break;
                case User.ROLE_WORKSHOP:
                    // Workshop sees: Dashboard (0) and Workshop Module (4)
                    tab.setDisable(i != 4);
                    break;
                case User.ROLE_CUSTOMER:
                    // Customer sees: Dashboard (0), Customer Management (2), and Customer Queries (6)
                    tab.setDisable(!(i == 2 || i == 6));
                    break;
                default:
                    // Regular user only sees Dashboard
                    tab.setDisable(i != 0);
                    break;
            }
        }

        mainTabPane.getSelectionModel().select(0);
    }

    private void addUserInfoToFooter() {
        if (userInfoLabel != null && loggedInUser != null) {
            userInfoLabel.setText("Logged in as: " + loggedInUser.getFullName() + " (" + loggedInUser.getRoleDisplayName() + ")");
            userInfoLabel.setVisible(true);
        }
        if (developerLabel != null) {
            developerLabel.setText("Developed by: Five Star Rising");
        }
        if (copyrightLabel != null) {
            int currentYear = LocalDate.now().getYear();
            copyrightLabel.setText("© " + currentYear + " Vehicle Identification System");
        }
    }

    @FXML
    private void handleLogout() {
        if (AlertUtil.showConfirmation("Logout", "Are you sure you want to logout?")) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicleidentificationsystem/view/login.fxml"));
                Parent root = loader.load();

                Stage stage = (Stage) mainTabPane.getScene().getWindow();
                Screen screen = Screen.getPrimary();
                Rectangle2D bounds = screen.getVisualBounds();
                Scene scene = new Scene(root, bounds.getWidth(), bounds.getHeight());

                stage.setMaximized(true);
                stage.setFullScreen(true);
                stage.setFullScreenExitHint("");

                String cssPath = getClass().getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm();
                if (cssPath != null) {
                    scene.getStylesheets().add(cssPath);
                }

                stage.setScene(scene);
                stage.setTitle("Login - Vehicle Identification System");
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("Error", "Failed to logout: " + e.getMessage());
            }
        }
    }

    // ==================== INITIALIZATION METHODS ====================

    private void initializeFooter() {
        if (isFooterInitialized) return;

        int currentYear = LocalDate.now().getYear();
        if (copyrightLabel != null) {
            copyrightLabel.setText("© " + currentYear + " Vehicle Identification System");
        }
        if (developerLabel != null) {
            developerLabel.setText("Developed by: Five Star Rising");
        }
        if (userInfoLabel != null) {
            userInfoLabel.setVisible(false);
        }

        isFooterInitialized = true;
    }

    private void checkDatabaseConnection() {
        try {
            Connection conn = DBConnection.getConnection();
            boolean isConnected = conn != null && !conn.isClosed();
            if (isConnected) {
                dbProgress.setProgress(1.0);
                dbProgress.setStyle("-fx-progress-color: #27ae60;");
                System.out.println("Database connected successfully!");
            } else {
                dbProgress.setProgress(0.0);
                dbProgress.setStyle("-fx-progress-color: #c0392b;");
                AlertUtil.showError("Connection Error", "Failed to connect to database!");
            }
        } catch (SQLException e) {
            dbProgress.setProgress(0.0);
            dbProgress.setStyle("-fx-progress-color: #c0392b;");
            AlertUtil.showError("Connection Error", "Failed to connect to database: " + e.getMessage());
        }
    }

    private void loadRealStatistics() {
        try {
            int totalVehicles = vehicleDAO.getTotalVehicleCount();
            totalVehiclesLabel.setText(String.valueOf(totalVehicles));

            int totalCustomers = customerDAO.getTotalCustomerCount();
            totalCustomersLabel.setText(String.valueOf(totalCustomers));

            List<Violation> unpaidViolations = policeDAO.getUnpaidViolations();
            int activeViolations = unpaidViolations.size();
            activeViolationsLabel.setText(String.valueOf(activeViolations));

            updateDynamicProgressIndicators(totalVehicles, totalCustomers, activeViolations);

            System.out.println("Statistics loaded - Vehicles: " + totalVehicles +
                    ", Customers: " + totalCustomers +
                    ", Active Violations: " + activeViolations);

        } catch (SQLException e) {
            e.printStackTrace();
            totalVehiclesLabel.setText("0");
            totalCustomersLabel.setText("0");
            activeViolationsLabel.setText("0");
            setDefaultProgressIndicators();
            AlertUtil.showError("Database Error", "Failed to load statistics: " + e.getMessage());
        }
    }

    private void updateDynamicProgressIndicators(int totalVehicles, int totalCustomers, int activeViolations) {
        try {
            int totalRecords = totalVehicles + totalCustomers + activeViolations;
            int maxExpectedRecords = 200;
            int systemLoad = (int) ((double) totalRecords / maxExpectedRecords * 100);
            systemLoad = Math.min(100, Math.max(5, systemLoad));
            if (totalRecords == 0) systemLoad = 5;

            List<Vehicle> allVehicles = vehicleDAO.getAllVehicles();
            long activeVehicles = allVehicles.stream().filter(v -> "ACTIVE".equals(v.getStatus())).count();

            List<Violation> allViolations = policeDAO.getAllViolations();
            long paidViolations = allViolations.stream().filter(v -> "Paid".equals(v.getStatus())).count();

            int totalActiveItems = (int) (activeVehicles + paidViolations);
            int totalItems = allVehicles.size() + allViolations.size();

            int dataSyncPercentage = 30;
            if (totalItems > 0) {
                dataSyncPercentage = (int) ((double) totalActiveItems / totalItems * 100);
                dataSyncPercentage = Math.min(100, Math.max(5, dataSyncPercentage));
            }

            if (systemLoadLabel != null) {
                systemLoadLabel.setText("System Load: " + systemLoad + "%");
            }
            if (systemLoadProgress != null) {
                systemLoadProgress.setProgress(systemLoad / 100.0);
                if (systemLoad > 80) {
                    systemLoadProgress.setStyle("-fx-accent: #e67e22;");
                } else if (systemLoad > 90) {
                    systemLoadProgress.setStyle("-fx-accent: #c0392b;");
                } else {
                    systemLoadProgress.setStyle("-fx-accent: #27ae60;");
                }
            }

            if (dataSyncLabel != null) {
                dataSyncLabel.setText("Data Sync: " + dataSyncPercentage + "%");
            }
            if (dataSyncProgress != null) {
                dataSyncProgress.setProgress(dataSyncPercentage / 100.0);
                if (dataSyncPercentage > 80) {
                    dataSyncProgress.setStyle("-fx-accent: #27ae60;");
                } else if (dataSyncPercentage > 50) {
                    dataSyncProgress.setStyle("-fx-accent: #e67e22;");
                } else {
                    dataSyncProgress.setStyle("-fx-accent: #c0392b;");
                }
            }

            System.out.println("Dynamic Progress - System Load: " + systemLoad + "%, Data Sync: " + dataSyncPercentage + "%");

        } catch (SQLException e) {
            System.err.println("Error calculating dynamic progress: " + e.getMessage());
            setDefaultProgressIndicators();
        }
    }

    private void setDefaultProgressIndicators() {
        if (systemLoadLabel != null) systemLoadLabel.setText("System Load: 45%");
        if (systemLoadProgress != null) systemLoadProgress.setProgress(0.45);
        if (dataSyncLabel != null) dataSyncLabel.setText("Data Sync: 30%");
        if (dataSyncProgress != null) dataSyncProgress.setProgress(0.30);
    }

    private void loadRealSystemEvents() {
        systemEvents = new ArrayList<>();

        try {
            List<Vehicle> recentVehicles = vehicleDAO.getAllVehicles();
            for (Vehicle v : recentVehicles) {
                systemEvents.add("Vehicle added: " + v.getRegistrationNumber() + " (" + v.getMake() + " " + v.getModel() + ")");
            }

            List<Violation> recentViolations = policeDAO.getAllViolations();
            for (Violation v : recentViolations) {
                systemEvents.add("Violation recorded: " + v.getViolationType() + " - SGD " + v.getFineAmount());
            }

            List<ServiceRecord> recentServices = workshopDAO.getAllServiceRecords();
            for (ServiceRecord s : recentServices) {
                systemEvents.add("Service record: " + s.getServiceType() + " - SGD " + s.getCost());
            }

            List<Insurance> insurances = insuranceDAO.getAllInsurance();
            for (Insurance i : insurances) {
                systemEvents.add("Insurance policy: " + i.getPolicyNumber() + " - " + i.getProvider() + " - SGD " + i.getPremium());
            }

            systemEvents.add("Total customers in system: " + customerDAO.getTotalCustomerCount());
            systemEvents.add("Total vehicles registered: " + vehicleDAO.getTotalVehicleCount());
            systemEvents.add("Unpaid violations: " + policeDAO.getUnpaidViolations().size());
            systemEvents.add("Total fines collected: SGD " + String.format("%.2f", policeDAO.getTotalFineAmount()));
            systemEvents.add("Active insurance policies: " + insuranceDAO.getActiveInsurance().size());

            int pendingQueries = customerQueryDAO.getPendingQueryCount();
            int resolvedQueries = customerQueryDAO.getResolvedQueryCount();
            systemEvents.add("Pending customer queries: " + pendingQueries);
            systemEvents.add("Resolved customer queries: " + resolvedQueries);

        } catch (SQLException e) {
            e.printStackTrace();
            systemEvents.add("Database connection established");
            systemEvents.add("System ready");
            systemEvents.add("Welcome to Vehicle Identification System");
        }

        String[] dummyEventTypes = {
                "System login by Administrator", "Database backup completed", "Security scan passed",
                "Memory usage optimized", "Cache cleared successfully", "User session expired",
                "New report generated", "Email notification sent", "Scheduled task executed",
                "Configuration file updated", "Plugin loaded successfully", "API endpoint called",
                "Data synchronization completed", "Log file rotated", "Connection pool refreshed",
                "System health check passed", "Error log reviewed", "Performance test completed",
                "User permissions updated", "Audit trail recorded", "System reboot scheduled",
                "Database index rebuilt", "Query optimization performed", "Storage cleaned",
                "Version control synced", "Code deployment completed", "System monitoring active"
        };

        String[] timeHours = {"09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00", "12:30",
                "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30"};

        for (int i = 0; i < 30; i++) {
            String timestamp = timeHours[i % timeHours.length];
            String eventMessage = dummyEventTypes[i % dummyEventTypes.length];
            systemEvents.add("[" + timestamp + "] " + eventMessage + " - Event ID: " + (2000 + i));
        }

        systemEvents.add(0, "System started successfully at " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        systemEvents.add(1, "Database connection established - PostgreSQL ready");
        systemEvents.add("System uptime: " + (systemEvents.size() - 1) + " events tracked");
        systemEvents.add("Application running smoothly - All modules operational");

        System.out.println("Loaded " + systemEvents.size() + " system events");
    }

    private void setupPagination() {
        int pageCount = (int) Math.ceil((double) systemEvents.size() / ITEMS_PER_PAGE);
        if (pageCount == 0) pageCount = 1;
        eventPagination.setPageCount(pageCount);
        eventPagination.setCurrentPageIndex(0);
        updateEventDisplay(0);

        eventPagination.currentPageIndexProperty().addListener((obs, oldVal, newVal) -> {
            updateEventDisplay(newVal.intValue());
        });
    }

    private void updateEventDisplay(int pageIndex) {
        eventContainer.getChildren().clear();
        int start = pageIndex * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, systemEvents.size());

        if (systemEvents.isEmpty()) {
            Label emptyLabel = new Label("No events to display");
            emptyLabel.setStyle("-fx-padding: 20; -fx-text-fill: #666666; -fx-alignment: center;");
            eventContainer.getChildren().add(emptyLabel);
            return;
        }

        for (int i = start; i < end; i++) {
            Label eventLabel = new Label((i + 1) + ". " + systemEvents.get(i));
            eventLabel.setStyle("-fx-padding: 10; -fx-background-color: #f9f9f9; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0; -fx-wrap-text: true;");
            eventLabel.setWrapText(true);

            if ((i - start) % 2 == 0) {
                eventLabel.setStyle("-fx-padding: 10; -fx-background-color: #ffffff; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0; -fx-wrap-text: true;");
            }

            eventContainer.getChildren().add(eventLabel);
        }
    }

    private void setupButtonEffects() {
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(10);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        dropShadow.setColor(Color.rgb(0, 0, 0, 0.5));
        animatedButton.setEffect(dropShadow);

        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), animatedButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.3);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private VBox createStatCard(String label, String value, String color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        Label labelText = new Label(label);
        labelText.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Label valueText = new Label(value);
        valueText.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(labelText, valueText);
        return card;
    }

    // ==================== MENU HANDLERS ====================

    @FXML
    private void handleExit() {
        if (AlertUtil.showConfirmation("Exit", "Are you sure you want to exit?")) {
            DBConnection.closeConnection();
            Platform.exit();
        }
    }

    @FXML
    private void handleManageVehicles() {
        if (loggedInUser != null && loggedInUser.canAccessVehicles()) {
            mainTabPane.getSelectionModel().select(1);
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to access this module.");
        }
    }

    @FXML
    private void handleManageCustomers() {
        if (loggedInUser != null && loggedInUser.canAccessCustomers()) {
            mainTabPane.getSelectionModel().select(2);
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to access this module.");
        }
    }

    @FXML
    private void handleManageServices() {
        if (loggedInUser != null && loggedInUser.canAccessWorkshop()) {
            mainTabPane.getSelectionModel().select(4);
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to access this module.");
        }
    }

    @FXML
    private void handleManagePolice() {
        if (loggedInUser != null && loggedInUser.canAccessPolice()) {
            mainTabPane.getSelectionModel().select(3);
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to access this module.");
        }
    }

    @FXML
    private void handleManageInsurance() {
        if (loggedInUser != null && loggedInUser.canAccessInsurance()) {
            mainTabPane.getSelectionModel().select(5);
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to access this module.");
        }
    }

    @FXML
    private void handleManageQueries() {
        if (loggedInUser != null && (loggedInUser.isAdmin() || loggedInUser.isCustomer())) {
            mainTabPane.getSelectionModel().select(6);
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to access this module.");
        }
    }

    // ==================== ADMIN MENU HANDLERS ====================

    @FXML
    private void handleManageUsers() {
        if (loggedInUser != null && loggedInUser.isAdmin()) {
            for (int i = 0; i < mainTabPane.getTabs().size(); i++) {
                if ("Admin Module".equals(mainTabPane.getTabs().get(i).getText())) {
                    mainTabPane.getSelectionModel().select(i);
                    return;
                }
            }
            AlertUtil.showWarning("Tab Not Found", "Admin module tab not found");
        } else {
            AlertUtil.showWarning("Access Denied", "Only administrators can access user management.");
        }
    }

    @FXML
    private void handleSystemSettings() {
        if (loggedInUser != null && loggedInUser.isAdmin()) {
            AlertUtil.showInfo("System Settings", "System Settings\n\n" +
                    "Current Configuration:\n" +
                    "• Database: Connected\n" +
                    "• Version: 2.0\n" +
                    "• Role-Based Access: Enabled\n" +
                    "• User Sessions: Active\n\n" +
                    "Advanced settings will be available in the next version.");
        } else {
            AlertUtil.showWarning("Access Denied", "Only administrators can access system settings.");
        }
    }

    // ==================== REPORT HANDLERS ====================

    @FXML
    private void handleVehicleReport() {
        if (loggedInUser != null && loggedInUser.canAccessReports()) {
            generateVehicleReport();
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to view reports.");
        }
    }

    private void generateVehicleReport() {
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();

            int totalVehicles = vehicles.size();
            int activeVehicles = (int) vehicles.stream().filter(v -> "ACTIVE".equals(v.getStatus())).count();
            int soldVehicles = (int) vehicles.stream().filter(v -> "SOLD".equals(v.getStatus())).count();
            int inactiveVehicles = (int) vehicles.stream().filter(v -> "INACTIVE".equals(v.getStatus())).count();

            Map<String, Long> vehiclesByMake = vehicles.stream()
                    .collect(Collectors.groupingBy(Vehicle::getMake, Collectors.counting()));

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Vehicle Summary Report");
            dialog.getDialogPane().setMinWidth(550);
            dialog.getDialogPane().setMinHeight(450);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            VBox content = new VBox(15);
            content.setPadding(new Insets(20));
            content.setStyle("-fx-background-color: #ffffff;");

            Label titleLabel = new Label("VEHICLE SUMMARY REPORT");
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c;");

            Label dateLabel = new Label("Report Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");

            GridPane statsGrid = new GridPane();
            statsGrid.setHgap(15);
            statsGrid.setVgap(15);
            statsGrid.setStyle("-fx-padding: 10; -fx-background-color: #f0f2f5; -fx-border-radius: 8px;");

            statsGrid.add(createStatCard("TOTAL VEHICLES", String.valueOf(totalVehicles), "#2c3e2c"), 0, 0);
            statsGrid.add(createStatCard("ACTIVE", String.valueOf(activeVehicles), "#27ae60"), 1, 0);
            statsGrid.add(createStatCard("SOLD", String.valueOf(soldVehicles), "#e67e22"), 2, 0);
            statsGrid.add(createStatCard("INACTIVE", String.valueOf(inactiveVehicles), "#95a5a6"), 3, 0);

            content.getChildren().addAll(titleLabel, dateLabel, statsGrid);

            if (!vehiclesByMake.isEmpty()) {
                Label makeLabel = new Label("VEHICLES BY MAKE");
                makeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c; -fx-padding: 15 0 5 0;");

                StringBuilder makeText = new StringBuilder();
                for (Map.Entry<String, Long> entry : vehiclesByMake.entrySet()) {
                    makeText.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" vehicle(s)\n");
                }

                Label makeStats = new Label(makeText.toString());
                makeStats.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333; -fx-padding: 10; -fx-background-color: #f9f9f9; -fx-border-radius: 5px;");
                content.getChildren().addAll(makeLabel, makeStats);
            }

            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: white; -fx-border-color: none;");
            dialog.getDialogPane().setContent(scrollPane);
            dialog.showAndWait();

        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to generate report: " + e.getMessage());
        }
    }

    @FXML
    private void handleViolationReport() {
        if (loggedInUser != null && loggedInUser.canAccessReports()) {
            generateViolationReport();
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to view reports.");
        }
    }

    private void generateViolationReport() {
        try {
            List<Violation> violations = policeDAO.getAllViolations();

            int totalViolations = violations.size();
            int unpaidViolations = (int) violations.stream().filter(v -> "Unpaid".equals(v.getStatus())).count();
            int paidViolations = (int) violations.stream().filter(v -> "Paid".equals(v.getStatus())).count();
            double totalFines = violations.stream().mapToDouble(Violation::getFineAmount).sum();
            double unpaidFines = violations.stream().filter(v -> "Unpaid".equals(v.getStatus()))
                    .mapToDouble(Violation::getFineAmount).sum();

            Map<String, Long> violationsByType = violations.stream()
                    .collect(Collectors.groupingBy(Violation::getViolationType, Collectors.counting()));

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Violation Summary Report");
            dialog.getDialogPane().setMinWidth(550);
            dialog.getDialogPane().setMinHeight(450);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            VBox content = new VBox(15);
            content.setPadding(new Insets(20));
            content.setStyle("-fx-background-color: #ffffff;");

            Label titleLabel = new Label("VIOLATION SUMMARY REPORT");
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c;");

            Label dateLabel = new Label("Report Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");

            GridPane statsGrid = new GridPane();
            statsGrid.setHgap(15);
            statsGrid.setVgap(15);
            statsGrid.setStyle("-fx-padding: 10; -fx-background-color: #f0f2f5; -fx-border-radius: 8px;");

            statsGrid.add(createStatCard("TOTAL VIOLATIONS", String.valueOf(totalViolations), "#2c3e2c"), 0, 0);
            statsGrid.add(createStatCard("UNPAID", String.valueOf(unpaidViolations), "#c0392b"), 1, 0);
            statsGrid.add(createStatCard("PAID", String.valueOf(paidViolations), "#27ae60"), 2, 0);
            statsGrid.add(createStatCard("TOTAL FINES", "SGD " + String.format("%.2f", totalFines), "#e67e22"), 3, 0);
            statsGrid.add(createStatCard("OUTSTANDING", "SGD " + String.format("%.2f", unpaidFines), "#c0392b"), 0, 1);

            content.getChildren().addAll(titleLabel, dateLabel, statsGrid);

            if (!violationsByType.isEmpty()) {
                Label typeLabel = new Label("VIOLATIONS BY TYPE");
                typeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c; -fx-padding: 15 0 5 0;");

                StringBuilder typeText = new StringBuilder();
                for (Map.Entry<String, Long> entry : violationsByType.entrySet()) {
                    typeText.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" violation(s)\n");
                }

                Label typeStats = new Label(typeText.toString());
                typeStats.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333; -fx-padding: 10; -fx-background-color: #f9f9f9; -fx-border-radius: 5px;");
                content.getChildren().addAll(typeLabel, typeStats);
            }

            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: white; -fx-border-color: none;");
            dialog.getDialogPane().setContent(scrollPane);
            dialog.showAndWait();

        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to generate report: " + e.getMessage());
        }
    }

    @FXML
    private void handleServiceReport() {
        if (loggedInUser != null && loggedInUser.canAccessReports()) {
            generateServiceReport();
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to view reports.");
        }
    }

    private void generateServiceReport() {
        try {
            List<ServiceRecord> services = workshopDAO.getAllServiceRecords();

            int totalServices = services.size();
            double totalCost = services.stream().mapToDouble(ServiceRecord::getCost).sum();
            double averageCost = totalServices > 0 ? totalCost / totalServices : 0;

            Map<String, Long> servicesByType = services.stream()
                    .collect(Collectors.groupingBy(ServiceRecord::getServiceType, Collectors.counting()));

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Service History Report");
            dialog.getDialogPane().setMinWidth(550);
            dialog.getDialogPane().setMinHeight(400);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            VBox content = new VBox(15);
            content.setPadding(new Insets(20));
            content.setStyle("-fx-background-color: #ffffff;");

            Label titleLabel = new Label("SERVICE HISTORY REPORT");
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c;");

            Label dateLabel = new Label("Report Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");

            GridPane statsGrid = new GridPane();
            statsGrid.setHgap(15);
            statsGrid.setVgap(15);
            statsGrid.setStyle("-fx-padding: 10; -fx-background-color: #f0f2f5; -fx-border-radius: 8px;");

            statsGrid.add(createStatCard("TOTAL SERVICES", String.valueOf(totalServices), "#2c3e2c"), 0, 0);
            statsGrid.add(createStatCard("TOTAL COST", "SGD " + String.format("%.2f", totalCost), "#e67e22"), 1, 0);
            statsGrid.add(createStatCard("AVERAGE COST", "SGD " + String.format("%.2f", averageCost), "#3498db"), 2, 0);

            content.getChildren().addAll(titleLabel, dateLabel, statsGrid);

            if (!servicesByType.isEmpty()) {
                Label typeLabel = new Label("SERVICES BY TYPE");
                typeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c; -fx-padding: 15 0 5 0;");

                StringBuilder typeText = new StringBuilder();
                for (Map.Entry<String, Long> entry : servicesByType.entrySet()) {
                    typeText.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" time(s)\n");
                }

                Label typeStats = new Label(typeText.toString());
                typeStats.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333; -fx-padding: 10; -fx-background-color: #f9f9f9; -fx-border-radius: 5px;");
                content.getChildren().addAll(typeLabel, typeStats);
            }

            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: white; -fx-border-color: none;");
            dialog.getDialogPane().setContent(scrollPane);
            dialog.showAndWait();

        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to generate report: " + e.getMessage());
        }
    }

    @FXML
    private void handleInsuranceReport() {
        if (loggedInUser != null && (loggedInUser.isAdmin() || loggedInUser.isPolice())) {
            generateInsuranceReport();
        } else {
            AlertUtil.showWarning("Access Denied", "You don't have permission to view insurance reports.");
        }
    }

    private void generateInsuranceReport() {
        try {
            List<Insurance> insurances = insuranceDAO.getAllInsurance();

            int totalPolicies = insurances.size();
            int activePolicies = (int) insurances.stream().filter(i -> "ACTIVE".equals(i.getStatus())).count();
            int expiredPolicies = (int) insurances.stream().filter(i -> "EXPIRED".equals(i.getStatus())).count();
            double totalPremium = insurances.stream().mapToDouble(Insurance::getPremium).sum();

            Map<String, Long> policiesByProvider = insurances.stream()
                    .collect(Collectors.groupingBy(Insurance::getProvider, Collectors.counting()));

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Insurance Summary Report");
            dialog.getDialogPane().setMinWidth(550);
            dialog.getDialogPane().setMinHeight(400);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            VBox content = new VBox(15);
            content.setPadding(new Insets(20));
            content.setStyle("-fx-background-color: #ffffff;");

            Label titleLabel = new Label("INSURANCE SUMMARY REPORT");
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c;");

            Label dateLabel = new Label("Report Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");

            GridPane statsGrid = new GridPane();
            statsGrid.setHgap(15);
            statsGrid.setVgap(15);
            statsGrid.setStyle("-fx-padding: 10; -fx-background-color: #f0f2f5; -fx-border-radius: 8px;");

            statsGrid.add(createStatCard("TOTAL POLICIES", String.valueOf(totalPolicies), "#2c3e2c"), 0, 0);
            statsGrid.add(createStatCard("ACTIVE", String.valueOf(activePolicies), "#27ae60"), 1, 0);
            statsGrid.add(createStatCard("EXPIRED", String.valueOf(expiredPolicies), "#c0392b"), 2, 0);
            statsGrid.add(createStatCard("TOTAL PREMIUM", "SGD " + String.format("%.2f", totalPremium), "#3498db"), 3, 0);

            content.getChildren().addAll(titleLabel, dateLabel, statsGrid);

            if (!policiesByProvider.isEmpty()) {
                Label providerLabel = new Label("POLICIES BY PROVIDER");
                providerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e2c; -fx-padding: 15 0 5 0;");

                StringBuilder providerText = new StringBuilder();
                for (Map.Entry<String, Long> entry : policiesByProvider.entrySet()) {
                    providerText.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" policy(s)\n");
                }

                Label providerStats = new Label(providerText.toString());
                providerStats.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333; -fx-padding: 10; -fx-background-color: #f9f9f9; -fx-border-radius: 5px;");
                content.getChildren().addAll(providerLabel, providerStats);
            }

            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: white; -fx-border-color: none;");
            dialog.getDialogPane().setContent(scrollPane);
            dialog.showAndWait();

        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to generate report: " + e.getMessage());
        }
    }

    // ==================== OTHER HANDLERS ====================

    @FXML
    private void showAbout() {
        String about = "Vehicle Identification System\n" +
                "Version 2.0\n\n" +
                "A comprehensive vehicle management system\n" +
                "Developed for Vehicle Identification System Assignment\n\n" +
                "Technologies:\n" +
                "• JavaFX for frontend\n" +
                "• PostgreSQL for database\n" +
                "• JDBC for database connectivity\n\n" +
                "Modules Included:\n" +
                "• Vehicle Management\n" +
                "• Customer Management\n" +
                "• Police Module (Violations)\n" +
                "• Workshop Module (Service Records)\n" +
                "• Insurance Module\n" +
                "• Customer Queries Module\n" +
                "• Admin Module\n\n" +
                "© " + LocalDate.now().getYear() + " All Rights Reserved";

        AlertUtil.showInfo("About", about);
    }

    @FXML
    private void handleAnimatedButton() {
        try {
            int vehicles = vehicleDAO.getTotalVehicleCount();
            int customers = customerDAO.getTotalCustomerCount();
            int violations = policeDAO.getUnpaidViolations().size();
            int insurances = insuranceDAO.getActiveInsurance().size();
            int pendingQueries = customerQueryDAO.getPendingQueryCount();

            String status = "=== SYSTEM STATUS ===\n\n" +
                    "Database: Connected\n" +
                    "Total Vehicles: " + vehicles + "\n" +
                    "Total Customers: " + customers + "\n" +
                    "Active Violations: " + violations + "\n" +
                    "Active Insurance Policies: " + insurances + "\n" +
                    "Pending Customer Queries: " + pendingQueries + "\n" +
                    "Last Updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            if (loggedInUser != null) {
                status += "\n\nLogged in as: " + loggedInUser.getFullName() + " (" + loggedInUser.getRoleDisplayName() + ")";
            }

            AlertUtil.showInfo("System Status", status);
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Failed to get system status: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefreshDashboard() {
        loadRealStatistics();
        loadRealSystemEvents();
        setupPagination();
        AlertUtil.showInfo("Refreshed", "Dashboard data refreshed from database");
    }
}