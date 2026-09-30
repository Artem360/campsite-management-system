package com.booking.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Shared field checks; domain constructors stay short and readable. */
final class ModelValidation {
    private ModelValidation() { }

    static String requiredText(String value, String field) {
        String normalized = optionalText(value);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank.");
        }
        return normalized;
    }

    static String optionalText(String value) {
        if (value == null) { return ""; }
        int start = 0;
        int end = value.length();
        while (start < end && padding(value.charAt(start))) { start++; }
        while (end > start && padding(value.charAt(end - 1))) { end--; }
        return value.substring(start, end);
    }

    private static boolean padding(char value) {
        return value <= 0x20 || Character.isWhitespace(value) || Character.isSpaceChar(value);
    }

    static void required(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }

    static void positive(long value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive.");
        }
    }

    static void nonNegative(double value, String field) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(field + " must be a finite non-negative number.");
        }
    }

    static BigDecimal money(BigDecimal value, String field) {
        required(value, field);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(field + " must not be negative.");
        }
        try {
            return value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(field + " must use whole euro cents.", exception);
        }
    }
}
