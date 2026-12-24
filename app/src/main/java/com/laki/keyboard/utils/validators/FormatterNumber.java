package com.laki.keyboard.utils.validators;

import java.util.Locale;

/**
 * Utility class to format numbers and durations into compact human-readable strings.
 */
public class FormatterNumber {

    /**
     * Formats large numbers into compact strings (e.g., 1.5k, 2.1M).
     */
    public static String format(long value) {
        if (value < 1000) {
            return String.valueOf(value);
        }
        if (value < 1000000) {
            return formatDecimal(value / 1000.0, "k");
        }
        if (value < 1000000000) {
            return formatDecimal(value / 1000000.0, "M");
        }
        return formatDecimal(value / 1000000000.0, "B");
    }

    /**
     * Formats duration in minutes to a human-readable string (m, h, d, mo, y).
     */
    public static String formatDuration(long minutes) {
        if (minutes < 0) return "0m";
        if (minutes < 60) {
            return minutes + "m";
        }
        double hours = minutes / 60.0;
        if (hours < 24) {
            return formatDecimal(hours, "h");
        }
        double days = hours / 24.0;
        if (days < 30) {
            return formatDecimal(days, "d");
        }
        double months = days / 30.44; // average month length
        if (months < 12) {
            return formatDecimal(months, "mo");
        }
        double years = days / 365.25;
        return formatDecimal(years, "y");
    }

    /**
     * Formats duration in milliseconds to a human-readable string.
     */
    public static String formatMillis(long millis) {
        if (millis < 1000) return millis + "ms";
        long seconds = millis / 1000;
        if (seconds < 60) return seconds + "s";
        return formatDuration(seconds / 60);
    }

    private static String formatDecimal(double value, String suffix) {
        String formatted = String.format(Locale.US, "%.1f", value);
        if (formatted.endsWith(".0")) {
            formatted = formatted.substring(0, formatted.length() - 2);
        }
        return formatted + suffix;
    }
}

