package ua.clinic.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

class ValidationHelper {

    static final List<String> SPECIALIZATIONS = List.of("CARDIOLOGY", "NEUROLOGY", "PEDIATRICS", "DENTISTRY");
    static final List<String> STATUSES = List.of("SCHEDULED", "IN_PROGRESS", "COMPLETED", "CANCELLED");

    private ValidationHelper() {
    }

    static <T> T requireNotNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        return value;
    }

    static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank, got: " + (value == null ? "null" : "\"" + value + "\""));
        }
        return value;
    }

    static double requirePositive(double value, String fieldName) {
        if (!(value > 0)) {
            throw new IllegalArgumentException(fieldName + " must be greater than 0, got: " + value);
        }
        return value;
    }

    static double requireNotNegative(double value, String fieldName) {
        if (!(value >= 0) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(fieldName + " must be a finite number >= 0, got: " + value);
        }
        return value;
    }

    static double requireInRange(double value, double min, double max, String fieldName) {
        if (!(value >= min && value <= max)) {
            throw new IllegalArgumentException(
                    fieldName + " must be between " + min + " and " + max + ", got: " + value);
        }
        return value;
    }

    static LocalDate requireNotFuture(LocalDate value, String fieldName) {
        requireNotNull(value, fieldName);
        if (value.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(fieldName + " must not be in the future, got: " + value);
        }
        return value;
    }

    static LocalTime requireAfter(LocalTime value, LocalTime start, String fieldName) {
        requireNotNull(value, fieldName);
        if (!value.isAfter(start)) {
            throw new IllegalArgumentException(fieldName + " must be after " + start + ", got: " + value);
        }
        return value;
    }

    static String requireAllowed(String value, List<String> allowed, String fieldName) {
        if (!allowed.contains(value)) {
            throw new IllegalArgumentException(fieldName + " must be one of " + allowed + ", got: " + value);
        }
        return value;
    }
}
