package com.example.vehicleidentificationsystem.util;



import java.time.LocalDate;
import java.time.Year;
import java.util.regex.Pattern;

public class Validator {

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@(.+)$"
    );

    // Phone validation pattern (Singapore numbers)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[689]\\d{7}$"
    );

    // Vehicle registration number validation (Singapore format)
    private static final Pattern REGISTRATION_PATTERN = Pattern.compile(
            "^[A-Z]{3}\\d{1,4}[A-Z]?$"
    );

    // License plate validation
    private static final Pattern LICENSE_PATTERN = Pattern.compile(
            "^[A-Z0-9]{5,15}$"
    );

    // Postal code validation (Singapore)
    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile(
            "^\\d{6}$"
    );

    // Name validation (letters, spaces, hyphens)
    private static final Pattern NAME_PATTERN = Pattern.compile(
            "^[A-Za-z\\s\\-']+$"
    );

    // Username validation (alphanumeric and underscore)
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[A-Za-z0-9_]{3,20}$"
    );

    // Password validation (at least 6 characters)
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^.{6,}$"
    );

    // Money amount validation
    private static final Pattern MONEY_PATTERN = Pattern.compile(
            "^\\d+(\\.\\d{1,2})?$"
    );

    // Year validation
    public static boolean isValidYear(int year) {
        int currentYear = Year.now().getValue();
        return year >= 1900 && year <= currentYear + 1;
    }

    // Email validation
    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty() && EMAIL_PATTERN.matcher(email).matches();
    }

    // Phone validation
    public static boolean isValidPhone(String phone) {
        return phone != null && !phone.trim().isEmpty() && PHONE_PATTERN.matcher(phone).matches();
    }

    // Registration number validation
    public static boolean isValidRegistrationNumber(String regNumber) {
        return regNumber != null && !regNumber.trim().isEmpty() &&
                REGISTRATION_PATTERN.matcher(regNumber.toUpperCase()).matches();
    }

    // License number validation
    public static boolean isValidLicenseNumber(String licenseNumber) {
        return licenseNumber != null && !licenseNumber.trim().isEmpty() &&
                LICENSE_PATTERN.matcher(licenseNumber.toUpperCase()).matches();
    }

    // Name validation
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() &&
                name.trim().length() >= 2 && name.trim().length() <= 100 &&
                NAME_PATTERN.matcher(name).matches();
    }

    // Username validation
    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    // Password validation
    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    // Money validation
    public static boolean isValidMoney(String amount) {
        return amount != null && !amount.trim().isEmpty() && MONEY_PATTERN.matcher(amount).matches();
    }

    // Positive number validation
    public static boolean isPositiveNumber(double number) {
        return number > 0;
    }

    // Positive integer validation
    public static boolean isPositiveInteger(int number) {
        return number > 0;
    }

    // Date validation
    public static boolean isValidDate(LocalDate date) {
        return date != null && !date.isAfter(LocalDate.now());
    }

    // Age validation (must be at least 18 years old)
    public static boolean isValidAge(LocalDate birthDate) {
        if (birthDate == null) return false;
        LocalDate today = LocalDate.now();
        int age = today.getYear() - birthDate.getYear();
        if (birthDate.plusYears(age).isAfter(today)) {
            age--;
        }
        return age >= 18 && age <= 120;
    }

    // Future date validation
    public static boolean isValidFutureDate(LocalDate date) {
        return date != null && !date.isBefore(LocalDate.now());
    }

    // Past date validation
    public static boolean isValidPastDate(LocalDate date) {
        return date != null && !date.isAfter(LocalDate.now());
    }

    // Not empty validation
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Text length validation
    public static boolean isValidTextLength(String text, int minLength, int maxLength) {
        return text != null && text.length() >= minLength && text.length() <= maxLength;
    }

    // Postal code validation
    public static boolean isValidPostalCode(String postalCode) {
        return postalCode != null && POSTAL_CODE_PATTERN.matcher(postalCode).matches();
    }

    // Number range validation
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    // Integer range validation
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    // Color code validation (simple hex color)
    public static boolean isValidColorCode(String colorCode) {
        return colorCode != null && (colorCode.matches("^#[A-Fa-f0-9]{6}$") ||
                colorCode.matches("^[A-Za-z]+$"));
    }

    // Vehicle identification number validation (VIN)
    public static boolean isValidVIN(String vin) {
        return vin != null && vin.length() == 17 && vin.matches("^[A-HJ-NPR-Z0-9]{17}$");
    }

    // License plate validation
    public static boolean isValidLicensePlate(String plate) {
        return plate != null && plate.matches("^[A-Z0-9]{6,8}$");
    }

    // Engine number validation
    public static boolean isValidEngineNumber(String engineNumber) {
        return engineNumber != null && engineNumber.length() >= 5 && engineNumber.length() <= 20;
    }

    // Chassis number validation
    public static boolean isValidChassisNumber(String chassisNumber) {
        return chassisNumber != null && chassisNumber.length() >= 8 && chassisNumber.length() <= 20;
    }

    // Validate all customer fields
    public static boolean validateCustomer(String name, String email, String phone, String address, String licenseNumber) {
        return isValidName(name) && isValidEmail(email) && isValidPhone(phone) &&
                isNotEmpty(address) && isValidLicenseNumber(licenseNumber);
    }

    // Validate all vehicle fields
    public static boolean validateVehicle(String registrationNumber, String make, String model,
                                          int year, String color, String engineNumber, String chassisNumber) {
        return isValidRegistrationNumber(registrationNumber) && isValidName(make) &&
                isValidName(model) && isValidYear(year) && isValidColorCode(color) &&
                isValidEngineNumber(engineNumber) && isValidChassisNumber(chassisNumber);
    }

    // Validate service record
    public static boolean validateServiceRecord(LocalDate serviceDate, String serviceType, double cost) {
        return isValidPastDate(serviceDate) && isNotEmpty(serviceType) && isPositiveNumber(cost);
    }

    // Validate violation
    public static boolean validateViolation(LocalDate violationDate, String violationType, double fineAmount) {
        return isValidPastDate(violationDate) && isNotEmpty(violationType) && isPositiveNumber(fineAmount);
    }
}