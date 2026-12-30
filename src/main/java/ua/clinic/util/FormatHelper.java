package ua.clinic.util;

import java.util.Locale;

class FormatHelper {

    private FormatHelper() {
    }

    static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    static String capitalize(String value) {
        String text = value.trim();
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    static String formatMoney(double value) {
        return String.format(Locale.US, "%.2f UAH", value);
    }
}
