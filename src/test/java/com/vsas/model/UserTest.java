package com.vsas.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    private User user;

    @BeforeEach
    void setUp() {
        user = new User("U001", "testuser", "test@example.com", "Test User");
    }

    @Test
    void testUserCreation() {
        assertNotNull(user);
        assertEquals("U001", user.getUserId());
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("Test User", user.getFullName());
        assertEquals(User.UserType.REGULAR, user.getUserType());
    }

    @Test
    void testDefaultUserIsGuest() {
        User guestUser = new User();
        assertEquals(User.UserType.GUEST, guestUser.getUserType());
        assertTrue(guestUser.isGuest());
        assertFalse(guestUser.isAdmin());
    }

    @Test
    void testAdminUser() {
        user.setUserType(User.UserType.ADMIN);
        assertTrue(user.isAdmin());
        assertFalse(user.isGuest());
    }

    @Test
    void testUserUpdate() {
        user.setEmail("newemail@example.com");
        user.setPhoneNumber("+1234567890");
        
        assertEquals("newemail@example.com", user.getEmail());
        assertEquals("+1234567890", user.getPhoneNumber());
    }

    @Test
    void testTimestamps() {
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }
}
