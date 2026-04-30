package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.AdminDAO;
import com.example.vehicleidentificationsystem.model.User;
import com.example.vehicleidentificationsystem.util.AlertUtil;
import com.example.vehicleidentificationsystem.util.ValidationUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class AdminController implements Initializable {

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> fullNameCol;
    @FXML private TableColumn<User, String> emailCol;
    @FXML private TableColumn<User, String> phoneCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private TableColumn<User, String> statusCol;
    @FXML private TextField searchField;

    @FXML private Label totalUsersLabel;
    @FXML private Label activeUsersLabel;
    @FXML private Label adminCountLabel;
    @FXML private Label policeCountLabel;
    @FXML private Label workshopCountLabel;
    @FXML private Label customerCountLabel;

    private AdminDAO adminDAO;
    private ObservableList<User> userList;
    private User loggedInAdmin;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            adminDAO = new AdminDAO();
            setupTableColumns();
            loadUsers();
            loadStatistics();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Initialization Error", "Failed to initialize admin module: " + e.getMessage());
        }
    }

    public void setLoggedInAdmin(User admin) {
        this.loggedInAdmin = admin;
    }

    private void setupTableColumns() {
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Add color coding for status
        statusCol.setCellFactory(column -> new TableCell<User, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("ACTIVE".equals(item)) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    private void loadUsers() {
        try {
            List<User> users = adminDAO.getAllUsers();
            userList = FXCollections.observableArrayList(users);
            userTable.setItems(userList);
            System.out.println("Loaded " + users.size() + " users");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to load users: " + e.getMessage());
        }
    }

    private void loadStatistics() {
        try {
            List<User> users = adminDAO.getAllUsers();
            int total = users.size();
            long active = users.stream().filter(u -> "ACTIVE".equals(u.getStatus())).count();
            long adminCount = users.stream().filter(u -> User.ROLE_ADMIN.equals(u.getRole())).count();
            long policeCount = users.stream().filter(u -> User.ROLE_POLICE.equals(u.getRole())).count();
            long workshopCount = users.stream().filter(u -> User.ROLE_WORKSHOP.equals(u.getRole())).count();
            long customerCount = users.stream().filter(u -> User.ROLE_CUSTOMER.equals(u.getRole())).count();

            totalUsersLabel.setText(String.valueOf(total));
            activeUsersLabel.setText(String.valueOf(active));
            adminCountLabel.setText(String.valueOf(adminCount));
            policeCountLabel.setText(String.valueOf(policeCount));
            workshopCountLabel.setText(String.valueOf(workshopCount));
            customerCountLabel.setText(String.valueOf(customerCount));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddUser() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Add New User");
        dialog.setHeaderText("Create User Account");

        ButtonType saveButtonType = new ButtonType("Create User", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        // Fields with validation
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        Label usernameError = new Label();
        usernameError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        usernameError.setVisible(false);

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");
        Label nameError = new Label();
        nameError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        nameError.setVisible(false);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        Label passwordError = new Label();
        passwordError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        passwordError.setVisible(false);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        Label emailError = new Label();
        emailError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        emailError.setVisible(false);

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        Label phoneError = new Label();
        phoneError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        phoneError.setVisible(false);

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.setItems(FXCollections.observableArrayList(
                User.ROLE_ADMIN, User.ROLE_POLICE, User.ROLE_WORKSHOP, User.ROLE_CUSTOMER, User.ROLE_USER
        ));
        roleCombo.setValue(User.ROLE_USER);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE"));
        statusCombo.setValue("ACTIVE");

        // Real-time validation
        usernameField.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                usernameError.setText("Username is required");
                usernameError.setVisible(true);
            } else if (val.length() < 3) {
                usernameError.setText("Username must be at least 3 characters");
                usernameError.setVisible(true);
            } else {
                usernameError.setVisible(false);
            }
        });

        fullNameField.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                nameError.setText("Full name is required");
                nameError.setVisible(true);
            } else if (!ValidationUtils.isValidName(val)) {
                nameError.setText("Name must be 2-50 letters");
                nameError.setVisible(true);
            } else {
                nameError.setVisible(false);
            }
        });

        passwordField.textProperty().addListener((obs, old, val) -> {
            if (val.isEmpty()) {
                passwordError.setText("Password is required");
                passwordError.setVisible(true);
            } else if (val.length() < 6) {
                passwordError.setText("Password must be at least 6 characters");
                passwordError.setVisible(true);
            } else {
                passwordError.setVisible(false);
            }
        });

        emailField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidEmail(val)) {
                emailError.setText("Enter valid email");
                emailError.setVisible(true);
            } else {
                emailError.setVisible(false);
            }
        });

        phoneField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidPhone(val)) {
                phoneError.setText("Phone must be 8 digits starting with 6,8,9");
                phoneError.setVisible(true);
            } else {
                phoneError.setVisible(false);
            }
        });

        grid.add(new Label("Username:*"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(usernameError, 2, 0);
        grid.add(new Label("Full Name:*"), 0, 1);
        grid.add(fullNameField, 1, 1);
        grid.add(nameError, 2, 1);
        grid.add(new Label("Password:*"), 0, 2);
        grid.add(passwordField, 1, 2);
        grid.add(passwordError, 2, 2);
        grid.add(new Label("Email:"), 0, 3);
        grid.add(emailField, 1, 3);
        grid.add(emailError, 2, 3);
        grid.add(new Label("Phone:"), 0, 4);
        grid.add(phoneField, 1, 4);
        grid.add(phoneError, 2, 4);
        grid.add(new Label("Role:"), 0, 5);
        grid.add(roleCombo, 1, 5);
        grid.add(new Label("Status:"), 0, 6);
        grid.add(statusCombo, 1, 6);

        dialog.getDialogPane().setContent(grid);

        final Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        // Enable save button when form is valid
        usernameField.textProperty().addListener((obs, old, val) ->
                saveButton.setDisable(val.trim().isEmpty() || val.length() < 3 ||
                        fullNameField.getText().trim().isEmpty() || passwordField.getText().isEmpty() ||
                        passwordField.getText().length() < 6));
        fullNameField.textProperty().addListener((obs, old, val) ->
                saveButton.setDisable(usernameField.getText().trim().isEmpty() || usernameField.getText().length() < 3 ||
                        val.trim().isEmpty() || passwordField.getText().isEmpty() || passwordField.getText().length() < 6));
        passwordField.textProperty().addListener((obs, old, val) ->
                saveButton.setDisable(usernameField.getText().trim().isEmpty() || usernameField.getText().length() < 3 ||
                        fullNameField.getText().trim().isEmpty() || val.isEmpty() || val.length() < 6));

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                User user = new User();
                user.setUsername(usernameField.getText().trim().toLowerCase());
                user.setPassword(passwordField.getText());
                user.setFullName(fullNameField.getText().trim());
                user.setEmail(emailField.getText().trim());
                user.setPhone(phoneField.getText().trim());
                user.setRole(roleCombo.getValue());
                user.setStatus(statusCombo.getValue());
                return user;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(user -> {
            try {
                adminDAO.addUser(user);
                loadUsers();
                loadStatistics();
                AlertUtil.showInfo("Success", "User created successfully!\nUsername: " + user.getUsername());
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to create user: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleEditUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a user to edit");
            return;
        }

        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Edit User");
        dialog.setHeaderText("Edit User: " + selected.getUsername());

        ButtonType saveButtonType = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        TextField fullNameField = new TextField(selected.getFullName());
        Label nameError = new Label();
        nameError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        nameError.setVisible(false);

        TextField emailField = new TextField(selected.getEmail());
        Label emailError = new Label();
        emailError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        emailError.setVisible(false);

        TextField phoneField = new TextField(selected.getPhone());
        Label phoneError = new Label();
        phoneError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 10px;");
        phoneError.setVisible(false);

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.setItems(FXCollections.observableArrayList(
                User.ROLE_ADMIN, User.ROLE_POLICE, User.ROLE_WORKSHOP, User.ROLE_CUSTOMER, User.ROLE_USER
        ));
        roleCombo.setValue(selected.getRole());

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE"));
        statusCombo.setValue(selected.getStatus());

        // Validation
        fullNameField.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                nameError.setText("Full name is required");
                nameError.setVisible(true);
            } else if (!ValidationUtils.isValidName(val)) {
                nameError.setText("Name must be 2-50 letters");
                nameError.setVisible(true);
            } else {
                nameError.setVisible(false);
            }
        });

        emailField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidEmail(val)) {
                emailError.setText("Enter valid email");
                emailError.setVisible(true);
            } else {
                emailError.setVisible(false);
            }
        });

        phoneField.textProperty().addListener((obs, old, val) -> {
            if (!val.isEmpty() && !ValidationUtils.isValidPhone(val)) {
                phoneError.setText("Phone must be 8 digits starting with 6,8,9");
                phoneError.setVisible(true);
            } else {
                phoneError.setVisible(false);
            }
        });

        grid.add(new Label("Username:"), 0, 0);
        grid.add(new Label(selected.getUsername()), 1, 0);
        grid.add(new Label("Full Name:*"), 0, 1);
        grid.add(fullNameField, 1, 1);
        grid.add(nameError, 2, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(emailError, 2, 2);
        grid.add(new Label("Phone:"), 0, 3);
        grid.add(phoneField, 1, 3);
        grid.add(phoneError, 2, 3);
        grid.add(new Label("Role:"), 0, 4);
        grid.add(roleCombo, 1, 4);
        grid.add(new Label("Status:"), 0, 5);
        grid.add(statusCombo, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                selected.setFullName(fullNameField.getText().trim());
                selected.setEmail(emailField.getText().trim());
                selected.setPhone(phoneField.getText().trim());
                selected.setRole(roleCombo.getValue());
                selected.setStatus(statusCombo.getValue());
                return selected;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(user -> {
            try {
                adminDAO.updateUser(user);
                loadUsers();
                loadStatistics();
                AlertUtil.showInfo("Success", "User updated successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to update user: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleResetPassword() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a user to reset password");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset password for: " + selected.getUsername());
        dialog.setContentText("Enter new password:");

        dialog.showAndWait().ifPresent(newPassword -> {
            if (newPassword.trim().isEmpty()) {
                AlertUtil.showWarning("Validation", "Password cannot be empty");
                return;
            }
            if (newPassword.length() < 6) {
                AlertUtil.showWarning("Validation", "Password must be at least 6 characters");
                return;
            }

            try {
                adminDAO.changePassword(selected.getUserId(), newPassword);
                AlertUtil.showInfo("Success", "Password reset successfully for " + selected.getUsername());
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to reset password: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleToggleStatus() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a user to enable/disable");
            return;
        }

        String newStatus = "ACTIVE".equals(selected.getStatus()) ? "INACTIVE" : "ACTIVE";
        String action = "ACTIVE".equals(selected.getStatus()) ? "disable" : "enable";

        if (AlertUtil.showConfirmation("Confirm", "Are you sure you want to " + action + " user: " + selected.getUsername() + "?")) {
            try {
                selected.setStatus(newStatus);
                adminDAO.updateUser(selected);
                loadUsers();
                loadStatistics();
                AlertUtil.showInfo("Success", "User " + (newStatus.equals("ACTIVE") ? "enabled" : "disabled") + " successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to update user status: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Selection", "Please select a user to delete");
            return;
        }

        // Prevent admin from deleting themselves
        if (loggedInAdmin != null && selected.getUserId() == loggedInAdmin.getUserId()) {
            AlertUtil.showWarning("Cannot Delete", "You cannot delete your own account");
            return;
        }

        if (AlertUtil.showConfirmation("Confirm Delete",
                "Delete user: " + selected.getUsername() + "?\n\nThis action cannot be undone.")) {
            try {
                adminDAO.deleteUser(selected.getUserId());
                loadUsers();
                loadStatistics();
                AlertUtil.showInfo("Success", "User deleted successfully!");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Failed to delete user: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadUsers();
            return;
        }

        try {
            List<User> results = adminDAO.searchUsers(searchTerm);
            userList = FXCollections.observableArrayList(results);
            userTable.setItems(userList);
        } catch (SQLException e) {
            AlertUtil.showError("Search Error", "Failed to search users: " + e.getMessage());
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadUsers();
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
        loadStatistics();
        AlertUtil.showInfo("Refreshed", "User list refreshed");
    }
}