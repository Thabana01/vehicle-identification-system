package com.example.vehicleidentificationsystem.util;

import javafx.scene.control.*;
import javafx.scene.paint.Color;
import java.time.LocalDate;
import java.time.Year;
import java.util.regex.Pattern;

public class ValidationUtils {

    // Validation Patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[689]\\d{7}$");
    private static final Pattern REGISTRATION_PATTERN = Pattern.compile("^[A-Z]{3}\\d{4}[A-Z]$");
    private static final Pattern LICENSE_PATTERN = Pattern.compile("^[A-Z0-9]{5,15}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z\\s\\-']{2,50}$");
    private static final Pattern YEAR_PATTERN = Pattern.compile("^(19|20)\\d{2}$");
    private static final Pattern MONEY_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    // Show error near field
    public static void showFieldError(Control field, Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setTextFill(Color.RED);
        field.setStyle("-fx-border-color: #c0392b; -fx-border-width: 2px; -fx-border-radius: 3px;");

        // Clear error after 3 seconds
        new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(3), e -> {
                    clearFieldError(field, errorLabel);
                })
        ).play();
    }

    public static void clearFieldError(Control field, Label errorLabel) {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        field.setStyle("");
    }

    public static void showSuccess(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setTextFill(Color.GREEN);

        new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(2), e -> {
                    errorLabel.setVisible(false);
                })
        ).play();
    }

    // Validation Methods
    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty() && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && !phone.trim().isEmpty() && PHONE_PATTERN.matcher(phone).matches();
    }

    public static boolean isValidRegistrationNumber(String regNumber) {
        return regNumber != null && !regNumber.trim().isEmpty() && REGISTRATION_PATTERN.matcher(regNumber.toUpperCase()).matches();
    }

    public static boolean isValidLicenseNumber(String license) {
        return license != null && !license.trim().isEmpty() && LICENSE_PATTERN.matcher(license.toUpperCase()).matches();
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && NAME_PATTERN.matcher(name).matches();
    }

    public static boolean isValidYear(int year) {
        int currentYear = Year.now().getValue();
        return year >= 1900 && year <= currentYear;
    }

    public static boolean isValidMoney(String amount) {
        return amount != null && !amount.trim().isEmpty() && MONEY_PATTERN.matcher(amount).matches();
    }

    public static boolean isValidDate(LocalDate date) {
        return date != null && !date.isAfter(LocalDate.now());
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}