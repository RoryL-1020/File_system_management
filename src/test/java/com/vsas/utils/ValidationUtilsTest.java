package com.vsas.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilsTest {

    @Test
    void testValidEmail() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("test.user@vsas.com"));
        assertTrue(ValidationUtils.isValidEmail("user123@test.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("a+b@example.org"));
    }

    @Test
    void testInvalidEmail() {
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
        assertFalse(ValidationUtils.isValidEmail("@example.com"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
        assertFalse(ValidationUtils.isValidEmail("user@.com"));
        assertFalse(ValidationUtils.isValidEmail("user @example.com"));
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    void testValidPhone() {
        assertTrue(ValidationUtils.isValidPhone("1234567"));
        assertTrue(ValidationUtils.isValidPhone("0412345678"));
        assertTrue(ValidationUtils.isValidPhone("+61412345678"));
        assertTrue(ValidationUtils.isValidPhone("123456789012345"));
    }

    @Test
    void testInvalidPhone() {
        assertFalse(ValidationUtils.isValidPhone("123456"));
        assertFalse(ValidationUtils.isValidPhone("1234567890123456"));
        assertFalse(ValidationUtils.isValidPhone("abc1234567"));
        assertFalse(ValidationUtils.isValidPhone("12 34 567"));
        assertFalse(ValidationUtils.isValidPhone(null));
    }

    @Test
    void testRequireValidEmail() {
        assertDoesNotThrow(() -> ValidationUtils.requireValidEmail("user@example.com"));
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireValidEmail("notanemail")
        );
        assertTrue(exception.getMessage().contains("Invalid email"));
    }

    @Test
    void testRequireValidPhone() {
        assertDoesNotThrow(() -> ValidationUtils.requireValidPhone("0412345678"));
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ValidationUtils.requireValidPhone("123")
        );
        assertTrue(exception.getMessage().contains("Invalid phone"));
    }
}

