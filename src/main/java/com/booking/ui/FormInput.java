package com.booking.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Parse user input; domain constructors still enforce the business rules. */
public final class FormInput {
    private FormInput() { }

    public static int integer(String text, String field) {
        try { return Integer.parseInt(required(text, field)); }
        catch (NumberFormatException exception) { throw invalid(field, "must be a whole number in range."); }
    }

    public static long identifier(String text, String field) {
        try { return Long.parseLong(required(text, field)); }
        catch (NumberFormatException exception) { throw invalid(field, "must be a whole numeric identifier."); }
    }

    public static double number(String text, String field) {
        try {
            double value = Double.parseDouble(required(text, field));
            if (!Double.isFinite(value)) { throw invalid(field, "must be finite."); }
            return value;
        } catch (NumberFormatException exception) { throw invalid(field, "must be a number using a decimal point."); }
    }

    public static BigDecimal money(String text, String field) {
        try { return new BigDecimal(required(text, field)); }
        catch (NumberFormatException exception) { throw invalid(field, "must be an EUR amount using a decimal point, for example 12.35."); }
    }

    public static LocalDate date(String text, String field) {
        try { return LocalDate.parse(required(text, field)); }
        catch (DateTimeParseException exception) { throw invalid(field, "must be a valid date in YYYY-MM-DD format."); }
    }

    private static String required(String text, String field) {
        if (text == null || text.isBlank()) { throw invalid(field, "is required."); }
        return text.strip();
    }

    private static IllegalArgumentException invalid(String field, String message) {
        return new IllegalArgumentException(field + " " + message);
    }
}
