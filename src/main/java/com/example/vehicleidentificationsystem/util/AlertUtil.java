package com.example.vehicleidentificationsystem.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;  // ADD THIS IMPORT
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Label;
import javafx.stage.StageStyle;

import java.util.Optional;

public class AlertUtil {

    // Show information alert
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);

        // Style the dialog
        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(AlertUtil.class.getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm());
        } catch (Exception e) {
            // CSS file might not exist yet, ignore
        }
        dialogPane.getStyleClass().add("alert-dialog");

        alert.showAndWait();
    }

    // Show error alert
    public static void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(AlertUtil.class.getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm());
        } catch (Exception e) {
            // CSS file might not exist yet, ignore
        }
        dialogPane.getStyleClass().add("alert-dialog");

        alert.showAndWait();
    }

    // Show warning alert
    public static void showWarning(String title, String message) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(AlertUtil.class.getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm());
        } catch (Exception e) {
            // CSS file might not exist yet, ignore
        }
        dialogPane.getStyleClass().add("alert-dialog");

        alert.showAndWait();
    }

    // Show confirmation dialog
    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(AlertUtil.class.getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm());
        } catch (Exception e) {
            // CSS file might not exist yet, ignore
        }
        dialogPane.getStyleClass().add("alert-dialog");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // Show Yes/No confirmation dialog
    public static boolean showYesNoConfirmation(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UTILITY);

        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(AlertUtil.class.getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm());
        } catch (Exception e) {
            // CSS file might not exist yet, ignore
        }
        dialogPane.getStyleClass().add("alert-dialog");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesButton;
    }

    // Show exception details
    public static void showException(String title, Exception e) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("An error occurred");
        alert.setContentText(e.getMessage());
        alert.initStyle(StageStyle.UTILITY);

        // Add expandable exception details
        String stackTrace = getStackTraceAsString(e);
        TextArea textArea = new TextArea(stackTrace);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);

        alert.getDialogPane().setExpandableContent(textArea);
        alert.getDialogPane().setExpanded(false);

        DialogPane dialogPane = alert.getDialogPane();
        try {
            dialogPane.getStylesheets().add(AlertUtil.class.getResource("/com/example/vehicleidentificationsystem/view/styles.css").toExternalForm());
        } catch (Exception ex) {
            // CSS file might not exist yet, ignore
        }

        alert.showAndWait();
    }

    // Helper method to convert stack trace to string
    private static String getStackTraceAsString(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.toString()).append("\n");
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("    at ").append(element.toString()).append("\n");
        }
        return sb.toString();
    }

    // Show loading dialog
    public static javafx.scene.control.Dialog<Void> showLoadingDialog(String title, String message) {
        javafx.scene.control.Dialog<Void> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle(title);
        dialog.initStyle(StageStyle.UTILITY);

        VBox content = new VBox(10);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));

        Label messageLabel = new Label(message);
        messageLabel.setStyle("-fx-font-size: 14px;");

        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setProgress(-1); // Indeterminate progress

        content.getChildren().addAll(progressIndicator, messageLabel);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);

        return dialog;
    }
}