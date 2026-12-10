package com.example.nickwilliamscs360project2.validation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validation layer. Every piece of user input is checked here before it can
 * reach the repository or the database. Pure Java, so it is fully unit testable.
 */
public final class InputValidator {

    public static final int MAX_ITEM_NAME_LENGTH = 50;
    public static final int MAX_QUANTITY = 100_000;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 64;

    public static final List<String> ALLOWED_ROLES = Collections.unmodifiableList(
            Arrays.asList("Floor Worker", "Manager", "Business Owner"));

    // Letters, numbers, spaces and a few common punctuation marks only
    private static final Pattern ITEM_NAME_PATTERN = Pattern.compile("[\\p{L}\\p{N} .,'&()/-]+");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("[A-Za-z0-9_.]{3,20}");

    private InputValidator() { }

    /** Returns the trimmed name if valid. */
    public static String validateItemName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Item name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_ITEM_NAME_LENGTH) {
            throw new ValidationException("Item name must be " + MAX_ITEM_NAME_LENGTH + " characters or less");
        }
        if (!ITEM_NAME_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Item name contains invalid characters");
        }
        return trimmed;
    }

    /** Parses raw text from a quantity field. Replaces the unchecked Integer.parseInt in the original code. */
    public static int parseQuantity(String text) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Quantity is required");
        }
        int quantity;
        try {
            quantity = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Quantity must be a whole number");
        }
        return validateQuantity(quantity);
    }

    public static int validateQuantity(int quantity) throws ValidationException {
        if (quantity < 0) {
            throw new ValidationException("Quantity cannot be negative");
        }
        if (quantity > MAX_QUANTITY) {
            throw new ValidationException("Quantity cannot exceed " + MAX_QUANTITY);
        }
        return quantity;
    }

    public static String validateUsername(String username) throws ValidationException {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username is required");
        }
        String trimmed = username.trim();
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Username must be 3-20 letters, numbers, _ or .");
        }
        return trimmed;
    }

    /** Strength rules for new accounts. Passwords are not trimmed so spaces are kept as typed. */
    public static String validateNewPassword(String password) throws ValidationException {
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password is required");
        }
        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be " + MIN_PASSWORD_LENGTH
                    + "-" + MAX_PASSWORD_LENGTH + " characters");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        if (!hasLetter || !hasDigit) {
            throw new ValidationException("Password must contain a letter and a number");
        }
        return password;
    }

    /** Login only checks presence, so existing accounts are not locked out by new rules. */
    public static String requirePassword(String password) throws ValidationException {
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password is required");
        }
        return password;
    }

    public static String validateRole(String role) throws ValidationException {
        if (role == null || !ALLOWED_ROLES.contains(role)) {
            throw new ValidationException("Please choose a valid role");
        }
        return role;
    }
}
