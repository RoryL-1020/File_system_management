package com.vsas.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {

    @Test
    void testPasswordHashing() {
        String password = "TestPassword123!";
        String hash = PasswordUtils.hashPassword(password);
        
        assertNotNull(hash);
        assertNotEquals(password, hash);
        assertTrue(hash.startsWith("$2a$"));
    }

    @Test
    void testPasswordVerification() {
        String password = "SecurePass456@";
        String hash = PasswordUtils.hashPassword(password);
        
        assertTrue(PasswordUtils.verifyPassword(password, hash));
        assertFalse(PasswordUtils.verifyPassword("WrongPassword", hash));
    }

    @Test
    void testPasswordStrength() {
        // Strong passwords
        assertTrue(PasswordUtils.isPasswordStrong("StrongPass123!"));
        assertTrue(PasswordUtils.isPasswordStrong("MyP@ssw0rd"));
        
        // Weak passwords
        assertFalse(PasswordUtils.isPasswordStrong("password"));
        assertFalse(PasswordUtils.isPasswordStrong("12345678"));
        assertFalse(PasswordUtils.isPasswordStrong("Password"));
        assertFalse(PasswordUtils.isPasswordStrong("Pass123"));
        assertFalse(PasswordUtils.isPasswordStrong("short"));
        assertFalse(PasswordUtils.isPasswordStrong(null));
    }

    @Test
    void testDifferentHashesForSamePassword() {
        String password = "TestPassword123!";
        String hash1 = PasswordUtils.hashPassword(password);
        String hash2 = PasswordUtils.hashPassword(password);
        
        assertNotEquals(hash1, hash2);
        assertTrue(PasswordUtils.verifyPassword(password, hash1));
        assertTrue(PasswordUtils.verifyPassword(password, hash2));
    }
}
