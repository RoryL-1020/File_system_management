package com.vsas.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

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

    @Test
    void testUserIdSetter() {
        user.setUserId("U002");
        assertEquals("U002", user.getUserId());
    }

    @Test
    void testUsernameSetter() {
        user.setUsername("newusername");
        assertEquals("newusername", user.getUsername());
    }

    @Test
    void testPasswordHashGetter() {
        // Test getter for password hash (this was not covered in original tests)
        assertNull(user.getPasswordHash());
        
        user.setPasswordHash("hashedpassword");
        assertEquals("hashedpassword", user.getPasswordHash());
    }

    @Test
    void testPasswordHashSetter() {
        user.setPasswordHash("newhashedpassword");
        assertEquals("newhashedpassword", user.getPasswordHash());
    }

    @Test
    void testFullNameSetter() {
        user.setFullName("New Full Name");
        assertEquals("New Full Name", user.getFullName());
    }

    @Test
    void testUserTypeSetter() {
        user.setUserType(User.UserType.ADMIN);
        assertEquals(User.UserType.ADMIN, user.getUserType());
        
        user.setUserType(User.UserType.REGULAR);
        assertEquals(User.UserType.REGULAR, user.getUserType());
        
        user.setUserType(User.UserType.GUEST);
        assertEquals(User.UserType.GUEST, user.getUserType());
    }

    @Test
    void testCreatedAtSetter() {
        LocalDateTime newTime = LocalDateTime.now().minusDays(1);
        user.setCreatedAt(newTime);
        assertEquals(newTime, user.getCreatedAt());
    }

    @Test
    void testUpdatedAtSetter() {
        LocalDateTime newTime = LocalDateTime.now().minusHours(2);
        user.setUpdatedAt(newTime);
        assertEquals(newTime, user.getUpdatedAt());
    }

    @Test
    void testUserTypeEnumValues() {
        // Test all enum values exist
        User.UserType[] types = User.UserType.values();
        assertEquals(3, types.length);
        
        // Test specific enum values
        assertEquals("GUEST", User.UserType.GUEST.toString());
        assertEquals("REGULAR", User.UserType.REGULAR.toString());
        assertEquals("ADMIN", User.UserType.ADMIN.toString());
    }

    @Test
    void testUserTypeEnumValueOf() {
        assertEquals(User.UserType.GUEST, User.UserType.valueOf("GUEST"));
        assertEquals(User.UserType.REGULAR, User.UserType.valueOf("REGULAR"));
        assertEquals(User.UserType.ADMIN, User.UserType.valueOf("ADMIN"));
    }

    @Test
    void testIsGuestMethod() {
        user.setUserType(User.UserType.GUEST);
        assertTrue(user.isGuest());
        assertFalse(user.isAdmin());
        
        user.setUserType(User.UserType.REGULAR);
        assertFalse(user.isGuest());
        assertFalse(user.isAdmin());
        
        user.setUserType(User.UserType.ADMIN);
        assertFalse(user.isGuest());
        assertTrue(user.isAdmin());
    }

    @Test
    void testIsAdminMethod() {
        user.setUserType(User.UserType.ADMIN);
        assertTrue(user.isAdmin());
        assertFalse(user.isGuest());
        
        user.setUserType(User.UserType.REGULAR);
        assertFalse(user.isAdmin());
        assertFalse(user.isGuest());
        
        user.setUserType(User.UserType.GUEST);
        assertFalse(user.isAdmin());
        assertTrue(user.isGuest());
    }

    @Test
    void testUserConstructorWithAllParameters() {
        User newUser = new User("U003", "constructoruser", "constructor@example.com", "Constructor User");
        
        assertEquals("U003", newUser.getUserId());
        assertEquals("constructoruser", newUser.getUsername());
        assertEquals("constructor@example.com", newUser.getEmail());
        assertEquals("Constructor User", newUser.getFullName());
        assertEquals(User.UserType.REGULAR, newUser.getUserType());
        assertNotNull(newUser.getCreatedAt());
        assertNotNull(newUser.getUpdatedAt());
    }

    @Test
    void testDefaultConstructor() {
        User defaultUser = new User();
        
        assertNull(defaultUser.getUserId());
        assertNull(defaultUser.getUsername());
        assertNull(defaultUser.getEmail());
        assertNull(defaultUser.getFullName());
        assertNull(defaultUser.getPasswordHash());
        assertNull(defaultUser.getPhoneNumber());
        assertEquals(User.UserType.GUEST, defaultUser.getUserType());
        assertNotNull(defaultUser.getCreatedAt());
        assertNotNull(defaultUser.getUpdatedAt());
    }

    @Test
    void testUserAvatarMethods() {
        // 测试头像相关方法
        assertFalse(user.hasAvatar());
        
        user.setAvatarPath("data/avatars/test.png");
        assertTrue(user.hasAvatar());
        assertEquals("data/avatars/test.png", user.getAvatarPath());
        
        LocalDateTime avatarTime = LocalDateTime.now();
        user.setAvatarUpdatedAt(avatarTime);
        assertEquals(avatarTime, user.getAvatarUpdatedAt());
        
        user.setAvatarPath(null);
        assertFalse(user.hasAvatar());
    }

    @Test
    void testUserAvatarWithBlankPath() {
        user.setAvatarPath("  ");
        assertFalse(user.hasAvatar(), "空白路径不应该算有头像");
    }

    @Test
    void testUserTypeTransitions() {
        // 测试用户类型的各种转换
        user.setUserType(User.UserType.GUEST);
        assertTrue(user.isGuest());
        assertFalse(user.isAdmin());
        
        user.setUserType(User.UserType.REGULAR);
        assertFalse(user.isGuest());
        assertFalse(user.isAdmin());
        
        user.setUserType(User.UserType.ADMIN);
        assertFalse(user.isGuest());
        assertTrue(user.isAdmin());
    }

    @Test
    void testUserPhoneNumberMethods() {
        user.setPhoneNumber("+61412345678");
        assertEquals("+61412345678", user.getPhoneNumber());
        
        user.setPhoneNumber("0400000000");
        assertEquals("0400000000", user.getPhoneNumber());
    }
}
