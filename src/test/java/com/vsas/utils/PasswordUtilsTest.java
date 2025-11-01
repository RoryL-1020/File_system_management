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
        // 强密码 - 符合所有要求：首字母大写+包含小写和数字+末尾特殊字符
        assertTrue(PasswordUtils.isPasswordStrong("StrongPass123!"));
        assertTrue(PasswordUtils.isPasswordStrong("MyPassword1@"));  // 修正：末尾必须是特殊字符
        
        // 弱密码 - 各种不符合要求的情况
        assertFalse(PasswordUtils.isPasswordStrong("password"));  // 没有大写字母开头
        assertFalse(PasswordUtils.isPasswordStrong("12345678"));  // 没有字母
        assertFalse(PasswordUtils.isPasswordStrong("Password"));  // 没有数字和特殊字符
        assertFalse(PasswordUtils.isPasswordStrong("Pass123"));   // 太短且没有特殊字符
        assertFalse(PasswordUtils.isPasswordStrong("short"));     // 太短
        assertFalse(PasswordUtils.isPasswordStrong(null));        // null值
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
        // 测试最小长度（8个字符）且符合所有要求：首字母大写+小写字母+数字+末尾特殊字符
        assertTrue(PasswordUtils.isPasswordStrong("Aa1aaaa!"));  // 修正：末尾必须是特殊字符
        
        // 测试更长的密码
        assertTrue(PasswordUtils.isPasswordStrong("VerySecurePassword123@"));  // 修正：末尾必须是特殊字符
        
        // 测试不同的特殊字符
        assertTrue(PasswordUtils.isPasswordStrong("Password1#"));  // 修正：末尾必须是特殊字符
        assertTrue(PasswordUtils.isPasswordStrong("TestAbc123$"));  // 修正：末尾必须是特殊字符
        assertTrue(PasswordUtils.isPasswordStrong("MyPassword0@"));  // 修正：末尾必须是特殊字符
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
