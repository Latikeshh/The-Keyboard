package com.laki.keyboard.utils.validators;

import java.util.regex.Pattern;

/**
 * Utility class for secure data handling and validation before database operations.
 */
public class InputValidator {

    // Strong regex for email validation following standard formats
    private static final String EMAIL_REGEX = 
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    
    public static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
    public static final Pattern ALPHABET_PATTERN = Pattern.compile("^[a-zA-Z]+$");
    public static final Pattern NUMERIC_PATTERN = Pattern.compile("^[0-9]+$");
    // Alphanumeric: contains both letters and numbers
    public static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile("^(?=.*[a-zA-Z])(?=.*[0-9])[a-zA-Z0-9]+$");

    private boolean allowPureNumeric = false;

    public InputValidator() {
    }

    public InputValidator(boolean allowPureNumeric) {
        this.allowPureNumeric = allowPureNumeric;
    }

    public void setAllowPureNumeric(boolean allowPureNumeric) {
        this.allowPureNumeric = allowPureNumeric;
    }

    /**
     * Validates if the input follows a standard email format.
     */
    public boolean isValidEmail(String input) {
        if (input == null) return false;
        return EMAIL_PATTERN.matcher(input.trim()).matches();
    }

    /**
     * Checks if the input contains only alphabetic characters.
     */
    public boolean isPureAlphabet(String input) {
        if (input == null) return false;
        return ALPHABET_PATTERN.matcher(input.trim()).matches();
    }

    /**
     * Checks if the input contains only numeric characters.
     */
    public boolean isPureNumeric(String input) {
        if (input == null) return false;
        return NUMERIC_PATTERN.matcher(input.trim()).matches();
    }

    /**
     * Checks if the input is an alphanumeric combination (letters + numbers mixed).
     */
    public boolean isAlphanumeric(String input) {
        if (input == null) return false;
        return ALPHANUMERIC_PATTERN.matcher(input.trim()).matches();
    }

    /**
     * Determines if the input should be saved to the database based on business rules.
     * Logic:
     * 1. Trim input.
     * 2. If it's alphanumeric or numericalpha -> Reject (erased logic).
     * 3. If it's an email -> Reject (as per user request for ZIP and accurate validation).
     * 4. If pure alphabet -> Allow.
     * 5. If pure numeric (and allowed via config) -> Allow.
     */
    public boolean shouldSave(String input) {
        if (input == null) return false;
        
        String trimmedInput = input.trim();
        if (trimmedInput.isEmpty()) return false;

        // Reject alphanumeric/numericalpha (mixed letters and numbers)
        if (isAlphanumeric(trimmedInput)) {
            return false;
        }

        // Reject emails (per request to not accept on downloadzip/be more accurate)
        if (isValidEmail(trimmedInput)) {
            return false;
        }

        if (isPureAlphabet(trimmedInput)) {
            return true;
        }

        if (allowPureNumeric && isPureNumeric(trimmedInput)) {
            return true;
        }

        return false;
    }
}

