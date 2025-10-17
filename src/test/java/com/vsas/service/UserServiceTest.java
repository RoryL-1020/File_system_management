package com.vsas.service;

import com.vsas.model.User;
import com.vsas.repository.UserRepository;
import com.vsas.utils.PasswordUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(userRepository);
        testUser = new User("user123", "testuser", "test@example.com", "Test User");
        testUser.setPhoneNumber("1234567890");
        testUser.setPasswordHash("hashedpassword");
    }

    @Test
    void testRegisterSuccess() {
        // Arrange
        String username = "newuser";
        String password = "StrongPassword123!";
        String email = "new@example.com";
        String phoneNumber = "9876543210";
        String fullName = "New User";
        String userId = "user456";

        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.isPasswordStrong(password)).thenReturn(true);
            mockedPasswordUtils.when(() -> PasswordUtils.hashPassword(password)).thenReturn("hashedpassword");

            when(userRepository.existsByUsername(username)).thenReturn(false);
            when(userRepository.existsByUserId(userId)).thenReturn(false);
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // Act
            User result = userService.register(username, password, email, phoneNumber, fullName, userId);

            // Assert
            assertNotNull(result);
            assertEquals(testUser, result);
            verify(userRepository).existsByUsername(username);
            verify(userRepository).existsByUserId(userId);
            verify(userRepository).save(any(User.class));
        }
    }

    @Test
    void testRegisterWithNullUsername() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.register(null, "password", "email", "phone", "name", "id");
        });
    }

    @Test
    void testRegisterWithBlankUsername() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.register("", "password", "email", "phone", "name", "id");
        });
    }

    @Test
    void testRegisterWithNullPassword() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.register("username", null, "email", "phone", "name", "id");
        });
    }

    @Test
    void testRegisterWithBlankPassword() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.register("username", "", "email", "phone", "name", "id");
        });
    }

    @Test
    void testRegisterWithExistingUsername() {
        // Arrange
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            userService.register("existinguser", "password", "email", "phone", "name", "id");
        });
    }

    @Test
    void testRegisterWithExistingUserId() {
        // Arrange
        when(userRepository.existsByUsername("username")).thenReturn(false);
        when(userRepository.existsByUserId("existingid")).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            userService.register("username", "password", "email", "phone", "name", "existingid");
        });
    }

    @Test
    void testRegisterWithWeakPassword() {
        // Arrange
        when(userRepository.existsByUsername("username")).thenReturn(false);
        when(userRepository.existsByUserId("userid")).thenReturn(false);

        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.isPasswordStrong("weak")).thenReturn(false);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                userService.register("username", "weak", "email", "phone", "name", "userid");
            });
        }
    }

    @Test
    void testRegisterWithNullUserId() {
        // Arrange
        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class);
             MockedStatic<UUID> mockedUUID = mockStatic(UUID.class)) {
            
            mockedPasswordUtils.when(() -> PasswordUtils.isPasswordStrong("password")).thenReturn(true);
            mockedPasswordUtils.when(() -> PasswordUtils.hashPassword("password")).thenReturn("hashed");
            
            UUID mockUUID = mock(UUID.class);
            when(mockUUID.toString()).thenReturn("generated-uuid");
            mockedUUID.when(UUID::randomUUID).thenReturn(mockUUID);
            
            when(userRepository.existsByUsername("username")).thenReturn(false);
            when(userRepository.existsByUserId("generated-uuid")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // Act
            User result = userService.register("username", "password", "email", "phone", "name", null);

            // Assert
            assertNotNull(result);
        }
    }

    @Test
    void testLoginSuccess() {
        // Arrange
        String username = "testuser";
        String password = "password123";

        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.verifyPassword(password, testUser.getPasswordHash())).thenReturn(true);
            when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));

            // Act
            User result = userService.login(username, password);

            // Assert
            assertNotNull(result);
            assertEquals(testUser, result);
            verify(userRepository).findByUsername(username);
        }
    }

    @Test
    void testLoginUserNotFound() {
        // Arrange
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.login("nonexistent", "password");
        });
    }

    @Test
    void testLoginInvalidPassword() {
        // Arrange
        String username = "testuser";
        String password = "wrongpassword";

        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.verifyPassword(password, testUser.getPasswordHash())).thenReturn(false);
            when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                userService.login(username, password);
            });
        }
    }

    @Test
    void testUpdateProfile() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> {
            userService.updateProfile("userid", testUser);
        });
    }

    @Test
    void testGetAllUsers() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> {
            userService.getAllUsers();
        });
    }
}
