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
    
    @Test
    void testPasswordStrengthWithAllRequirements() {
        // Test minimum length (8 chars) with all requirements
        assertTrue(PasswordUtils.isPasswordStrong("Aa1!aaaa"));
        
        // Test longer password
        assertTrue(PasswordUtils.isPasswordStrong("VerySecure@Password123"));
        
        // Test with different special characters
        assertTrue(PasswordUtils.isPasswordStrong("Pass#word1"));
        assertTrue(PasswordUtils.isPasswordStrong("Test$123Abc"));
        assertTrue(PasswordUtils.isPasswordStrong("MyP@ssw0rd"));
    }
    
    @Test
    void testPasswordStrengthMissingRequirements() {
        // Missing uppercase
        assertFalse(PasswordUtils.isPasswordStrong("lowercase123!"));
        
        // Missing lowercase
        assertFalse(PasswordUtils.isPasswordStrong("UPPERCASE123!"));
        
        // Missing digit
        assertFalse(PasswordUtils.isPasswordStrong("NoDigit!Pass"));
        
        // Missing special char
        assertFalse(PasswordUtils.isPasswordStrong("NoSpecial123"));
        
        // Too short (7 chars)
        assertFalse(PasswordUtils.isPasswordStrong("Aa1!aaa"));
        
        // Empty string
        assertFalse(PasswordUtils.isPasswordStrong(""));
    }
    
    @Test
    void testVerifyPasswordEdgeCases() {
        String password = "ValidPassword123!";
        String hash = PasswordUtils.hashPassword(password);
        
        // Correct password
        assertTrue(PasswordUtils.verifyPassword(password, hash));
        
        // Similar but different passwords
        assertFalse(PasswordUtils.verifyPassword("validPassword123!", hash));
        assertFalse(PasswordUtils.verifyPassword("ValidPassword123", hash));
        assertFalse(PasswordUtils.verifyPassword("ValidPassword124!", hash));
    }
}
