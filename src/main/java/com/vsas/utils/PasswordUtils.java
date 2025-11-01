package com.vsas.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class PasswordUtils {
    private static final int BCRYPT_ROUNDS = 12;

    /**
     * Hash a password using BCrypt
     */
    public static String hashPassword(String password) {
        return BCrypt.withDefaults().hashToString(BCRYPT_ROUNDS, password.toCharArray());
    }

    /**
     * Verify a password against a hash
     */
    public static boolean verifyPassword(String password, String hash) {
        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), hash);
        return result.verified;
    }

    /**
     * Validate password strength
     * Requirements:
     * - Minimum 8 characters
     * - Must start with uppercase letter
     * - Must contain lowercase letters
     * - Must contain at least one digit
     * - Must end with a special character (!@#$%^&*)
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        // Check first character is uppercase
        if (!Character.isUpperCase(password.charAt(0))) {
            return false;
        }

        // Check last character is special character
        char lastChar = password.charAt(password.length() - 1);
        String specialChars = "!@#$%^&*";
        if (specialChars.indexOf(lastChar) == -1) {
            return false;
        }

        // Check has lowercase and digit
        boolean hasLower = false;
        boolean hasDigit = false;

        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }

        return hasLower && hasDigit;
    }
}
