package com.campushub.app.util;

/**
 * Validates password strength for registration and password reset.
 */
public final class PasswordValidator {

    private PasswordValidator() {
    }

    /**
     * Returns true when password is at least 8 characters, contains no spaces,
     * and includes at least one uppercase letter, one lowercase letter, and one digit.
     */
    public static boolean isStrong(String password) {
        if (password == null || password.length() < 8 || password.contains(" ")) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        return hasUpper && hasLower && hasDigit;
    }
}
