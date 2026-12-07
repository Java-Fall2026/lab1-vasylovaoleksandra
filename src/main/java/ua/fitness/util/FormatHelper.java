package ua.fitness.util;

import java.util.Locale;

final class FormatHelper {
    private FormatHelper() {}

    static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    static String capitalize(String value) {
        value=value.trim();
        if(value.isEmpty()) return value;
        return value.substring(0,1).toUpperCase(Locale.ROOT)+value.substring(1).toLowerCase(Locale.ROOT);
    }

    static String formatMoney(double value) {
        return String.format(Locale.US,"%.2f",value);
    }
}