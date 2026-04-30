package com.example.vehicleidentificationsystem.controller;

import com.example.vehicleidentificationsystem.dao.AdminDAO;
import com.example.vehicleidentificationsystem.model.User;
import com.example.vehicleidentificationsystem.util.AlertUtil;
import com.example.vehicleidentificationsystem.util.ValidationUtils;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    // Error labels for real-time validation
    @FXML private Label usernameError;
    @FXML private Label passwordError;

    private AdminDAO adminDAO;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        adminDAO = new AdminDAO();
        errorLabel.setVisible(false);

        // Initialize error labels
        if (usernameError != null) usernameError.setVisible(false);
        if (passwordError != null) passwordError.setVisible(false);

        // Add real-time validation listeners
        setupValidation();

        // Enable login button only when both fields are filled and valid
        loginButton.disableProperty().bind(
                usernameField.textProperty().isEmpty()
                        .or(passwordField.textProperty().isEmpty())
        );

        // Set focus on username field
        Platform.runLater(() -> usernameField.requestFocus());
    }

    private void setupValidation() {
        // Username validation
        usernameField.textProperty().addListener((obs, old, val) -> {
            if (val.trim().isEmpty()) {
                if (usernameError != null) {
                    usernameError.setText("Username is required");
                    usernameError.setVisible(true);
                    usernameField.setStyle("-fx-border-color: #c0392b; -fx-border-width: 1px;");
                }
            } else if (val.length() < 3) {
                if (usernameError != null) {
                    usernameError.setText("Username must be at least 3 characters");
                    usernameError.setVisible(true);
                    usernameField.setStyle("-fx-border-color: #c0392b; -fx-border-width: 1px;");
                }
            } else if (val.length() > 20) {
                if (usernameError != null) {
                    usernameError.setText("Username cannot exceed 20 characters");
                    usernameError.setVisible(true);
                    usernameField.setStyle("-fx-border-color: #c0392b; -fx-border-width: 1px;");
                }
            } else {
                if (usernameError != null) {
                    usernameError.setVisible(false);
                    usernameField.setStyle("");
                }
            }
        });

        // Password validation
        passwordField.textProperty().addListener((obs, old, val) -> {
            if (val.isEmpty()) {
                if (passwordError != null) {
                    passwordError.setText("Password is required");
                    passwordError.setVisible(true);
                    passwordField.setStyle("-fx-border-color: #c0392b; -fx-border-width: 1px;");
                }
            } else if (val.length() < 6) {
                if (passwordError != null) {
                    passwordError.setText("Password must be at least 6 characters");
                    passwordError.setVisible(true);
                    passwordField.setStyle("-fx-border-color: #c0392b; -fx-border-width: 1px;");
                }
            } else {
                if (passwordError != null) {
                    passwordError.setVisible(false);
                    passwordField.setStyle("");
                }
            }
        });
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Final validation before login
        if (username.isEmpty()) {
            if (usernameError != null) {
                usernameError.setText("Username is required");
                usernameError.setVisible(true);
            }
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            if (passwordError != null) {
                passwordError.setText("Password is required");
                passwordError.setVisible(true);
            }
            passwordField.requestFocus();
            return;
        }

        if (username.length() < 3) {
            if (usernameError != null) {
                usernameError.setText("Username must be at least 3 characters");
                usernameError.setVisible(true);
            }
            return;
        }

        if (password.length() < 6) {
            if (passwordError != null) {
                passwordError.setText("Password must be at least 6 characters");
                passwordError.setVisible(true);
            }
            return;
        }

        try {
            User user = adminDAO.authenticate(username, password);

            if (user != null) {
                System.out.println("Login successful: " + user.getFullName() + " (" + user.getRole() + ")");
                openMainApplication(user);
            } else {
                errorLabel.setText("Invalid username or password!");
                errorLabel.setVisible(true);
                // Highlight fields on invalid login
                usernameField.setStyle("-fx-border-color: #c0392b; -fx-border-width: 2px;");
                passwordField.setStyle("-fx-border-color: #c0392b; -fx-border-width: 2px;");

                // Clear highlighting after 3 seconds
                new javafx.animation.Timeline(
                        new javafx.animation.KeyFrame(javafx.util.Duration.seconds(3), e -> {
                            usernameField.setStyle("");
                            passwordField.setStyle("");
                            errorLabel.setVisible(false);
                        })
                ).play();
            }
        } catch (Exception e) {
            errorLabel.setText("Database error: " + e.getMessage());
            errorLabel.setVisible(true);
            e.printStackTrace();
        }
    }

    private void openMainApplication(User loggedInUser) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicleidentificationsystem/view/main.fxml"));
            Parent root = loader.load();

            MainController mainController = loader.getController();
            mainController.setLoggedInUser(loggedInUser);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());

            String cssPath = getClass().getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm();
            if (cssPath != null) {
                scene.getStylesheets().add(cssPath);
            }

            stage.setMaximized(true);
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - " + loggedInUser.getFullName());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to open application: " + e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicleidentificationsystem/view/welcome.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());

            String cssPath = getClass().getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm();
            if (cssPath != null) {
                scene.getStylesheets().add(cssPath);
            }

            stage.setMaximized(true);
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - Welcome");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to return to welcome page: " + e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        Platform.exit();
        System.exit(0);
    }
}