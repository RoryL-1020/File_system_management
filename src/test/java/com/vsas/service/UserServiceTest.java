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

    // ==================== US-012: Update User Profile Tests - Kaffa ====================
    
    @Test
    void testUpdatePasswordSuccess() {
        // Arrange
        String userId = "user123";
        String oldPassword = "OldPassword123!";
        String newPassword = "NewPassword456!";
        
        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.verifyPassword(oldPassword, testUser.getPasswordHash())).thenReturn(true);
            mockedPasswordUtils.when(() -> PasswordUtils.isPasswordStrong(newPassword)).thenReturn(true);
            mockedPasswordUtils.when(() -> PasswordUtils.hashPassword(newPassword)).thenReturn("newhashedpassword");
            
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            
            // Act
            User result = userService.updatePassword(userId, oldPassword, newPassword);
            
            // Assert
            assertNotNull(result);
            verify(userRepository).findByUserId(userId);
            verify(userRepository).save(any(User.class));
        }
    }
    
    @Test
    void testUpdatePasswordWithWrongOldPassword() {
        // Arrange
        String userId = "user123";
        String oldPassword = "WrongPassword";
        String newPassword = "NewPassword456!";
        
        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.verifyPassword(oldPassword, testUser.getPasswordHash())).thenReturn(false);
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                userService.updatePassword(userId, oldPassword, newPassword);
            });
        }
    }
    
    @Test
    void testUpdatePasswordWithWeakNewPassword() {
        // Arrange
        String userId = "user123";
        String oldPassword = "OldPassword123!";
        String newPassword = "weak";
        
        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.verifyPassword(oldPassword, testUser.getPasswordHash())).thenReturn(true);
            mockedPasswordUtils.when(() -> PasswordUtils.isPasswordStrong(newPassword)).thenReturn(false);
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                userService.updatePassword(userId, oldPassword, newPassword);
            });
        }
    }
    
    @Test
    void testUpdatePasswordUserNotFound() {
        // Arrange
        when(userRepository.findByUserId("nonexistent")).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.updatePassword("nonexistent", "OldPass123!", "NewPass456!");
        });
    }
    
    @Test
    void testUpdateEmailSuccess() {
        // Arrange
        String userId = "user123";
        String newEmail = "newemail@example.com";
        
        try (MockedStatic<com.vsas.utils.ValidationUtils> mockedValidationUtils = mockStatic(com.vsas.utils.ValidationUtils.class)) {
            mockedValidationUtils.when(() -> com.vsas.utils.ValidationUtils.isValidEmail(newEmail)).thenReturn(true);
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            when(userRepository.findByEmail(newEmail)).thenReturn(Optional.empty());
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            
            // Act
            User result = userService.updateEmail(userId, newEmail);
            
            // Assert
            assertNotNull(result);
            verify(userRepository).findByUserId(userId);
            verify(userRepository).findByEmail(newEmail);
            verify(userRepository).save(any(User.class));
        }
    }
    
    @Test
    void testUpdateEmailInvalidFormat() {
        // Arrange
        String userId = "user123";
        String invalidEmail = "invalid-email";
        
        try (MockedStatic<com.vsas.utils.ValidationUtils> mockedValidationUtils = mockStatic(com.vsas.utils.ValidationUtils.class)) {
            mockedValidationUtils.when(() -> com.vsas.utils.ValidationUtils.isValidEmail(invalidEmail)).thenReturn(false);
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                userService.updateEmail(userId, invalidEmail);
            });
        }
    }
    
    @Test
    void testUpdateEmailAlreadyInUse() {
        // Arrange
        String userId = "user123";
        String newEmail = "existing@example.com";
        User otherUser = new User("other456", "otheruser", "other@example.com", "Other User");
        
        try (MockedStatic<com.vsas.utils.ValidationUtils> mockedValidationUtils = mockStatic(com.vsas.utils.ValidationUtils.class)) {
            mockedValidationUtils.when(() -> com.vsas.utils.ValidationUtils.isValidEmail(newEmail)).thenReturn(true);
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            when(userRepository.findByEmail(newEmail)).thenReturn(Optional.of(otherUser));
            
            // Act & Assert
            assertThrows(IllegalStateException.class, () -> {
                userService.updateEmail(userId, newEmail);
            });
        }
    }
    
    @Test
    void testUpdatePhoneSuccess() {
        // Arrange
        String userId = "user123";
        String newPhone = "0987654321";
        
        try (MockedStatic<com.vsas.utils.ValidationUtils> mockedValidationUtils = mockStatic(com.vsas.utils.ValidationUtils.class)) {
            mockedValidationUtils.when(() -> com.vsas.utils.ValidationUtils.isValidPhone(newPhone)).thenReturn(true);
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            
            // Act
            User result = userService.updatePhone(userId, newPhone);
            
            // Assert
            assertNotNull(result);
            verify(userRepository).findByUserId(userId);
            verify(userRepository).save(any(User.class));
        }
    }
    
    @Test
    void testUpdatePhoneInvalidFormat() {
        // Arrange
        String userId = "user123";
        String invalidPhone = "invalid";
        
        try (MockedStatic<com.vsas.utils.ValidationUtils> mockedValidationUtils = mockStatic(com.vsas.utils.ValidationUtils.class)) {
            mockedValidationUtils.when(() -> com.vsas.utils.ValidationUtils.isValidPhone(invalidPhone)).thenReturn(false);
            when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
            
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                userService.updatePhone(userId, invalidPhone);
            });
        }
    }
    
    @Test
    void testUpdateFullNameSuccess() {
        // Arrange
        String userId = "user123";
        String newFullName = "Updated User Name";
        
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        // Act
        User result = userService.updateFullName(userId, newFullName);
        
        // Assert
        assertNotNull(result);
        verify(userRepository).findByUserId(userId);
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    void testUpdateFullNameEmpty() {
        // Arrange
        String userId = "user123";
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.updateFullName(userId, "");
        });
    }

    @Test
    void testGetAllUsers() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> {
            userService.getAllUsers();
        });
    }

    // ==================== Admin APIs Tests - Rory ====================

    @Test
    void testGetAllUsersForAdmin_SucceedsForAdmin() {
        User admin = new User("admin-1", "admin", "a@b.com", "Admin");
        admin.setUserType(User.UserType.ADMIN);
        when(userRepository.findByUserId("admin-1")).thenReturn(Optional.of(admin));
        when(userRepository.findAll()).thenReturn(java.util.Arrays.asList(testUser));

        List<User> users = userService.getAllUsersForAdmin("admin-1");
        assertEquals(1, users.size());
        verify(userRepository).findByUserId("admin-1");
        verify(userRepository).findAll();
    }

    @Test
    void testGetAllUsersForAdmin_FailsForNonAdmin() {
        User notAdmin = new User("u-1", "u", "u@b.com", "User");
        notAdmin.setUserType(User.UserType.REGULAR);
        when(userRepository.findByUserId("u-1")).thenReturn(Optional.of(notAdmin));

        assertThrows(IllegalStateException.class, () -> userService.getAllUsersForAdmin("u-1"));
    }

    @Test
    void testDeleteUser_AsAdmin_Succeeds() {
        User admin = new User("admin-1", "admin", "a@b.com", "Admin");
        admin.setUserType(User.UserType.ADMIN);
        when(userRepository.findByUserId("admin-1")).thenReturn(Optional.of(admin));
        when(userRepository.findByUserId("target")).thenReturn(Optional.of(testUser));

        assertDoesNotThrow(() -> userService.deleteUser("target", "admin-1"));
        verify(userRepository).deleteByUserId("target");
    }

    @Test
    void testDeleteUser_AsAdminCannotDeleteSelf() {
        User admin = new User("admin-1", "admin", "a@b.com", "Admin");
        admin.setUserType(User.UserType.ADMIN);
        when(userRepository.findByUserId("admin-1")).thenReturn(Optional.of(admin));

        assertThrows(IllegalStateException.class, () -> userService.deleteUser("admin-1", "admin-1"));
    }

    @Test
    void testDeleteUser_FailsForNonAdmin() {
        User notAdmin = new User("u-1", "u", "u@b.com", "User");
        notAdmin.setUserType(User.UserType.REGULAR);
        when(userRepository.findByUserId("u-1")).thenReturn(Optional.of(notAdmin));

        assertThrows(IllegalStateException.class, () -> userService.deleteUser("target", "u-1"));
    }

    @Test
    void testCreateUserByAdmin_Succeeds() {
        User admin = new User("admin-1", "admin", "a@b.com", "Admin");
        admin.setUserType(User.UserType.ADMIN);
        when(userRepository.findByUserId("admin-1")).thenReturn(Optional.of(admin));
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByUserId(anyString())).thenReturn(false);

        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.isPasswordStrong("StrongPass123!"))
                    .thenReturn(true);
            mockedPasswordUtils.when(() -> PasswordUtils.hashPassword("StrongPass123!"))
                    .thenReturn("hashed");

            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            User created = userService.createUserByAdmin("newuser", "StrongPass123!", "n@e.com", "0400000000", "New User", "id-x", "admin-1");
            assertNotNull(created);
            assertEquals(User.UserType.REGULAR, created.getUserType());
        }
    }

    @Test
    void testCreateAdminUser_Authorized() {
        User admin = new User("admin-1", "admin", "a@b.com", "Admin");
        admin.setUserType(User.UserType.ADMIN);
        when(userRepository.findByUserId("admin-1")).thenReturn(Optional.of(admin));
        when(userRepository.existsByUsername("newadmin")).thenReturn(false);
        when(userRepository.existsByUserId(anyString())).thenReturn(false);

        try (MockedStatic<PasswordUtils> mockedPasswordUtils = mockStatic(PasswordUtils.class)) {
            mockedPasswordUtils.when(() -> PasswordUtils.isPasswordStrong("StrongPass123!"))
                    .thenReturn(true);
            mockedPasswordUtils.when(() -> PasswordUtils.hashPassword("StrongPass123!"))
                    .thenReturn("hashed");

            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            User created = userService.createAdminUser("newadmin", "StrongPass123!", "na@e.com", "0400000001", "New Admin", "id-y", "admin-1");
            assertNotNull(created);
            assertEquals(User.UserType.ADMIN, created.getUserType());
        }
    }

    @Test
    void testCreateAdminUser_Unauthorized() {
        User notAdmin = new User("u-1", "u", "u@b.com", "User");
        notAdmin.setUserType(User.UserType.REGULAR);
        when(userRepository.findByUserId("u-1")).thenReturn(Optional.of(notAdmin));

        assertThrows(IllegalStateException.class, () ->
                userService.createAdminUser("x", "StrongPass123!", "x@y.com", "0400", "X", "id", "u-1")
        );
    }
}
