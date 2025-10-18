package com.vsas.utils;

import java.util.regex.Pattern;

public final class ValidationUtils {
    private ValidationUtils() {}

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE =
            Pattern.compile("^\\+?[0-9]{7,15}$");

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE.matcher(phone).matches();
    }

    public static void requireValidEmail(String email) {
        if (!isValidEmail(email)) throw new IllegalArgumentException("Invalid email format.");
    }

    public static void requireValidPhone(String phone) {
        if (!isValidPhone(phone)) throw new IllegalArgumentException(
                "Invalid phone format.");
    }
}
