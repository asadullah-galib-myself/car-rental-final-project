package com.carrental.util;

import com.carrental.exception.ValidationException;

/** Reusable input checks used by the setters of the model classes. */
public final class Validator {
    private Validator() { }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " must not be empty.");
        }
        return value.trim();
    }

    public static double requirePositive(double value, String field) {
        if (!(value > 0)) {
            throw new ValidationException(field + " must be greater than zero.");
        }
        return value;
    }

    public static double requireRange(double value, double min, double max, String field) {
        if (!(value >= min && value <= max)) {
            throw new ValidationException(field + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    /** Returns null for blank input, otherwise a trimmed valid e-mail. */
    public static String optionalEmail(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String email = value.trim();
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ValidationException("E-mail address is not valid.");
        }
        return email;
    }

    /** Returns null for blank input, otherwise a trimmed valid phone number. */
    public static String optionalPhone(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String phone = value.trim();
        if (!phone.matches("[+0-9 ()\\-]{5,20}")) {
            throw new ValidationException("Phone number is not valid.");
        }
        return phone;
    }
}
