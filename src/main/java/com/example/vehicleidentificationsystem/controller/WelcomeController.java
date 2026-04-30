package com.example.vehicleidentificationsystem.controller;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

import java.net.URL;
import java.util.ResourceBundle;

public class WelcomeController implements Initializable {

    @FXML private Button loginButton;
    @FXML private Button homeButton;
    @FXML private Button featuresButton;
    @FXML private Button contactButton;
    @FXML private ScrollPane mainScrollPane;

    private Timeline pulseAnimation;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Use Platform.runLater to prevent UI freezing
        Platform.runLater(() -> {
            setupButtonAnimation();
            setupButtonHoverEffects();
            setupNavigation();
        });
    }

    private void setupNavigation() {
        if (homeButton != null) {
            homeButton.setOnAction(e -> {
                if (mainScrollPane != null) {
                    scrollToSection(0);
                }
            });
        }
        if (featuresButton != null) {
            featuresButton.setOnAction(e -> {
                if (mainScrollPane != null) {
                    scrollToSection(0.4);
                }
            });
        }
        if (contactButton != null) {
            contactButton.setOnAction(e -> {
                if (mainScrollPane != null) {
                    scrollToSection(0.7);
                }
            });
        }
    }

    private void scrollToSection(double vvalue) {
        if (mainScrollPane != null) {
            // Smooth animated scrolling without freezing
            Timeline timeline = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(mainScrollPane.vvalueProperty(), mainScrollPane.getVvalue())),
                    new KeyFrame(Duration.millis(500), new KeyValue(mainScrollPane.vvalueProperty(), vvalue))
            );
            timeline.play();
        }
    }

    @FXML
    private void handleHome() {
        scrollToSection(0);
    }

    @FXML
    private void handleFeatures() {
        scrollToSection(0.4);
    }

    @FXML
    private void handleContact() {
        scrollToSection(0.7);
    }

    private void setupButtonAnimation() {
        pulseAnimation = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(loginButton.scaleXProperty(), 1)),
                new KeyFrame(Duration.ZERO, new KeyValue(loginButton.scaleYProperty(), 1)),
                new KeyFrame(Duration.millis(600), new KeyValue(loginButton.scaleXProperty(), 1.05)),
                new KeyFrame(Duration.millis(600), new KeyValue(loginButton.scaleYProperty(), 1.05)),
                new KeyFrame(Duration.millis(1200), new KeyValue(loginButton.scaleXProperty(), 1)),
                new KeyFrame(Duration.millis(1200), new KeyValue(loginButton.scaleYProperty(), 1))
        );
        pulseAnimation.setCycleCount(Timeline.INDEFINITE);
        pulseAnimation.setAutoReverse(true);
        pulseAnimation.play();
    }

    private void setupButtonHoverEffects() {
        loginButton.setOnMouseEntered(event -> {
            pulseAnimation.stop();
            loginButton.setScaleX(1.08);
            loginButton.setScaleY(1.08);
            loginButton.setStyle("-fx-background-color: #219a52; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 14 45; -fx-background-radius: 30; -fx-cursor: hand;");

            DropShadow shadow = new DropShadow();
            shadow.setColor(Color.valueOf("#27ae60"));
            shadow.setRadius(15);
            shadow.setSpread(0.3);
            loginButton.setEffect(shadow);
        });

        loginButton.setOnMouseExited(event -> {
            loginButton.setScaleX(1);
            loginButton.setScaleY(1);
            loginButton.setStyle("-fx-background-color: #2d5a2d; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 14 45; -fx-background-radius: 30; -fx-cursor: hand;");

            DropShadow shadow = new DropShadow();
            shadow.setColor(Color.valueOf("#2d5a2d"));
            shadow.setRadius(8);
            shadow.setSpread(0.2);
            loginButton.setEffect(shadow);
            pulseAnimation.play();
        });
    }

    @FXML
    private void handleLogin() {
        pulseAnimation.stop();

        Timeline clickAnimation = new Timeline(
                new KeyFrame(Duration.millis(0), new KeyValue(loginButton.scaleXProperty(), 0.95)),
                new KeyFrame(Duration.millis(0), new KeyValue(loginButton.scaleYProperty(), 0.95)),
                new KeyFrame(Duration.millis(100), new KeyValue(loginButton.scaleXProperty(), 1)),
                new KeyFrame(Duration.millis(100), new KeyValue(loginButton.scaleYProperty(), 1))
        );

        clickAnimation.setOnFinished(event -> openLoginScreen());
        clickAnimation.play();
    }

    private void openLoginScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicleidentificationsystem/view/login.fxml"));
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
            stage.setTitle("Login - Vehicle Identification System");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}