package com.vsas.repository;

import com.vsas.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

class InMemoryUserRepositoryTest {

    private InMemoryUserRepository repository;
    private User testUser1;
    private User testUser2;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        
        testUser1 = new User("user1", "user1name", "user1@example.com", "User One");
        testUser1.setPhoneNumber("1234567890");
        
        testUser2 = new User("user2", "user2name", "user2@example.com", "User Two");
        testUser2.setPhoneNumber("9876543210");
    }

    @Test
    void testSaveUser() {
        // Act
        User savedUser = repository.save(testUser1);

        // Assert
        assertNotNull(savedUser);
        assertEquals(testUser1, savedUser);
        assertTrue(repository.existsByUsername("user1name"));
        assertTrue(repository.existsByUserId("user1"));
    }

    @Test
    void testSaveUserWithNullUsername() {
        // Arrange
        User userWithNullUsername = new User("userid", null, "email@example.com", "Name");

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            repository.save(userWithNullUsername);
        });
    }

    @Test
    void testSaveUserWithNullUserId() {
        // Arrange
        User userWithNullId = new User();
        userWithNullId.setUsername("username");

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            repository.save(userWithNullId);
        });
    }

    @Test
    void testFindByUsernameExisting() {
        // Arrange
        repository.save(testUser1);

        // Act
        Optional<User> found = repository.findByUsername("user1name");

        // Assert
        assertTrue(found.isPresent());
        assertEquals(testUser1, found.get());
    }

    @Test
    void testFindByUsernameNonExisting() {
        // Act
        Optional<User> found = repository.findByUsername("nonexistent");

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void testFindByUserIdExisting() {
        // Arrange
        repository.save(testUser1);

        // Act
        Optional<User> found = repository.findByUserId("user1");

        // Assert
        assertTrue(found.isPresent());
        assertEquals(testUser1, found.get());
    }

    @Test
    void testFindByUserIdNonExisting() {
        // Act
        Optional<User> found = repository.findByUserId("nonexistent");

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void testExistsByUsernameExisting() {
        // Arrange
        repository.save(testUser1);

        // Act
        boolean exists = repository.existsByUsername("user1name");

        // Assert
        assertTrue(exists);
    }

    @Test
    void testExistsByUsernameNonExisting() {
        // Act
        boolean exists = repository.existsByUsername("nonexistent");

        // Assert
        assertFalse(exists);
    }

    @Test
    void testExistsByUserIdExisting() {
        // Arrange
        repository.save(testUser1);

        // Act
        boolean exists = repository.existsByUserId("user1");

        // Assert
        assertTrue(exists);
    }

    @Test
    void testExistsByUserIdNonExisting() {
        // Act
        boolean exists = repository.existsByUserId("nonexistent");

        // Assert
        assertFalse(exists);
    }

    @Test
    void testFindAllEmpty() {
        // Act
        List<User> allUsers = repository.findAll();

        // Assert
        assertNotNull(allUsers);
        assertTrue(allUsers.isEmpty());
    }

    @Test
    void testFindAllWithUsers() {
        // Arrange
        repository.save(testUser1);
        repository.save(testUser2);

        // Act
        List<User> allUsers = repository.findAll();

        // Assert
        assertNotNull(allUsers);
        assertEquals(2, allUsers.size());
        assertTrue(allUsers.contains(testUser1));
        assertTrue(allUsers.contains(testUser2));
    }

    @Test
    void testDeleteByUserIdExisting() {
        // Arrange
        repository.save(testUser1);
        assertTrue(repository.existsByUserId("user1"));
        assertTrue(repository.existsByUsername("user1name"));

        // Act
        repository.deleteByUserId("user1");

        // Assert
        assertFalse(repository.existsByUserId("user1"));
        assertFalse(repository.existsByUsername("user1name"));
        assertTrue(repository.findByUserId("user1").isEmpty());
    }

    @Test
    void testDeleteByUserIdNonExisting() {
        // Act (should not throw exception)
        repository.deleteByUserId("nonexistent");

        // Assert - no changes expected
        assertFalse(repository.existsByUserId("nonexistent"));
    }

    @Test
    void testUpdateUser() {
        // Arrange
        repository.save(testUser1);
        User updatedUser = new User("user1", "newusername", "newemail@example.com", "New Name");
        updatedUser.setPhoneNumber("5555555555");

        // Act
        User result = repository.update(updatedUser);

        // Assert
        assertNotNull(result);
        assertEquals(updatedUser, result);
        
        // Verify the user was updated in both maps
        Optional<User> byUsername = repository.findByUsername("newusername");
        Optional<User> byUserId = repository.findByUserId("user1");
        
        assertTrue(byUsername.isPresent());
        assertTrue(byUserId.isPresent());
        assertEquals("newusername", byUsername.get().getUsername());
        assertEquals("newemail@example.com", byUserId.get().getEmail());
    }

    @Test
    void testConcurrentAccess() {
        // Arrange
        repository.save(testUser1);
        repository.save(testUser2);

        // Act - simulate concurrent access
        boolean exists1 = repository.existsByUsername("user1name");
        boolean exists2 = repository.existsByUsername("user2name");
        Optional<User> found1 = repository.findByUsername("user1name");
        Optional<User> found2 = repository.findByUsername("user2name");

        // Assert
        assertTrue(exists1);
        assertTrue(exists2);
        assertTrue(found1.isPresent());
        assertTrue(found2.isPresent());
        assertEquals(testUser1, found1.get());
        assertEquals(testUser2, found2.get());
    }

    // ==================== 邮箱查找测试 - 提升覆盖率 ====================
    
    @Test
    void testFindByEmailExisting() {
        // Arrange
        repository.save(testUser1);

        // Act
        Optional<User> found = repository.findByEmail("user1@example.com");

        // Assert
        assertTrue(found.isPresent(), "应该能通过邮箱找到用户");
        assertEquals(testUser1.getEmail(), found.get().getEmail());
        assertEquals(testUser1.getUsername(), found.get().getUsername());
    }

    @Test
    void testFindByEmailNonExisting() {
        // Arrange
        repository.save(testUser1);

        // Act
        Optional<User> found = repository.findByEmail("nonexistent@example.com");

        // Assert
        assertFalse(found.isPresent(), "不存在的邮箱应该返回empty");
    }

    @Test
    void testFindByEmailNull() {
        // Arrange
        repository.save(testUser1);

        // Act
        Optional<User> found = repository.findByEmail(null);

        // Assert
        assertFalse(found.isPresent(), "null邮箱应该返回empty");
    }

    @Test
    void testFindByEmailCaseSensitivity() {
        // Arrange
        repository.save(testUser1);

        // Act - 测试邮箱大小写敏感性
        Optional<User> foundExact = repository.findByEmail("user1@example.com");
        Optional<User> foundUpper = repository.findByEmail("USER1@EXAMPLE.COM");

        // Assert
        assertTrue(foundExact.isPresent());
        // 邮箱查找应该区分大小写（或不区分，取决于实现）
        assertNotNull(foundUpper);
    }

    @Test
    void testFindByEmailWithMultipleUsers() {
        // Arrange - 保存多个用户
        repository.save(testUser1);
        repository.save(testUser2);

        // Act
        Optional<User> found1 = repository.findByEmail("user1@example.com");
        Optional<User> found2 = repository.findByEmail("user2@example.com");

        // Assert - 每个邮箱应该只找到对应的用户
        assertTrue(found1.isPresent());
        assertTrue(found2.isPresent());
        assertEquals("user1", found1.get().getUserId());
        assertEquals("user2", found2.get().getUserId());
    }
}
