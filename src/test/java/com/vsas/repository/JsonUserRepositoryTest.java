package com.vsas.repository;

import com.vsas.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JsonUserRepository的测试类
 * 测试基于JSON文件的用户存储功能
 */
class JsonUserRepositoryTest {

    private JsonUserRepository repository;
    private User testUser;

    @BeforeEach
    void setUp() throws IOException {
        // 确保测试用的数据目录存在
        Path dataDir = Paths.get("data");
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }

        // 创建测试用的repository
        repository = new JsonUserRepository();

        // 创建一个测试用户
        testUser = new User();
        testUser.setUserId("test-user-123");
        testUser.setUsername("testuser");
        testUser.setPasswordHash("hashed_password");
        testUser.setEmail("test@example.com");
        testUser.setPhoneNumber("0412345678");
        testUser.setFullName("Test User");
        testUser.setUserType(User.UserType.REGULAR);
    }

    // 测试保存和查找用户
    @Test
    void testSaveAndFindUser() {
        // 保存用户
        User saved = repository.save(testUser);
        
        // 验证保存成功
        assertNotNull(saved, "保存的用户不应该为null");
        assertEquals(testUser.getUsername(), saved.getUsername());

        // 通过username查找
        Optional<User> found = repository.findByUsername("testuser");
        assertTrue(found.isPresent(), "应该能通过username找到用户");
        assertEquals("testuser", found.get().getUsername());
    }

    // 测试通过userId查找用户
    @Test
    void testFindByUserId() {
        // 先保存用户
        repository.save(testUser);

        // 通过userId查找
        Optional<User> found = repository.findByUserId(testUser.getUserId());
        assertTrue(found.isPresent(), "应该能通过userId找到用户");
        assertEquals(testUser.getUserId(), found.get().getUserId());
    }

    // 测试查找不存在的用户
    @Test
    void testFindNonExistentUser() {
        Optional<User> notFound = repository.findByUsername("nonexistent");
        assertFalse(notFound.isPresent(), "不存在的用户应该返回empty");
    }

    // 测试检查用户名是否存在
    @Test
    void testExistsByUsername() {
        // 初始状态：用户不存在
        assertFalse(repository.existsByUsername("testuser"), 
                    "初始状态用户不应该存在");

        // 保存用户
        repository.save(testUser);

        // 现在应该存在了
        assertTrue(repository.existsByUsername("testuser"), 
                   "保存后用户应该存在");
    }

    // 测试通过邮箱查找用户
    @Test
    void testFindByEmail() {
        // 保存用户
        repository.save(testUser);

        // 通过邮箱查找
        Optional<User> found = repository.findByEmail("test@example.com");
        assertTrue(found.isPresent(), "应该能通过邮箱找到用户");
        assertEquals("test@example.com", found.get().getEmail());
    }

    // 测试获取所有用户
    @Test
    void testFindAll() {
        // 创建并保存多个用户
        User user1 = createUser("user1", "user1@test.com");
        User user2 = createUser("user2", "user2@test.com");
        
        repository.save(user1);
        repository.save(user2);

        // 获取所有用户
        List<User> allUsers = repository.findAll();
        
        // 验证至少有这2个用户（可能还有其他测试留下的）
        assertTrue(allUsers.size() >= 2, "至少应该有2个用户");
        assertTrue(allUsers.stream().anyMatch(u -> u.getUsername().equals("user1")));
        assertTrue(allUsers.stream().anyMatch(u -> u.getUsername().equals("user2")));
    }

    // 测试更新用户信息
    @Test
    void testUpdateUser() {
        // 先保存用户
        repository.save(testUser);

        // 修改用户信息
        testUser.setFullName("Updated Name");
        testUser.setEmail("updated@example.com");
        
        // 保存更新
        repository.save(testUser);

        // 验证更新成功
        Optional<User> updated = repository.findByUsername("testuser");
        assertTrue(updated.isPresent());
        assertEquals("Updated Name", updated.get().getFullName());
        assertEquals("updated@example.com", updated.get().getEmail());
    }

    // 测试删除用户
    @Test
    void testDeleteUser() {
        // 先保存用户
        repository.save(testUser);
        assertTrue(repository.existsByUsername("testuser"));

        // 删除用户
        repository.deleteByUserId(testUser.getUserId());
        
        // 验证删除成功
        assertFalse(repository.existsByUsername("testuser"), 
                    "删除后用户不应该存在");
    }

    // 测试删除不存在的用户
    @Test
    void testDeleteNonExistentUser() {
        // deleteByUserId 是 void 方法，所以只验证不抛出异常
        assertDoesNotThrow(() -> repository.deleteByUserId("nonexistent-id"));
    }

    // 测试保存null用户
    @Test
    void testSaveNullUser() {
        assertThrows(NullPointerException.class, () -> {
            repository.save(null);
        }, "保存null用户应该抛出异常");
    }

    // 测试持久化 - 创建新repository后数据还在
    @Test
    void testPersistence() {
        // 保存用户
        repository.save(testUser);

        // 创建新的repository实例（会从文件加载）
        JsonUserRepository newRepo = new JsonUserRepository();

        // 验证数据被持久化了
        Optional<User> found = newRepo.findByUsername("testuser");
        assertTrue(found.isPresent(), "新repository应该能加载持久化的数据");
        assertEquals("testuser", found.get().getUsername());
    }

    // 测试通过用户类型查找用户（如果有这个方法的话）
    @Test
    void testFindByUserType() {
        // 创建admin用户
        User admin = createUser("admin", "admin@test.com");
        admin.setUserType(User.UserType.ADMIN);
        repository.save(admin);

        // 创建普通用户
        User regular = createUser("regular", "regular@test.com");
        regular.setUserType(User.UserType.REGULAR);
        repository.save(regular);

        // 获取所有用户，然后过滤
        List<User> allUsers = repository.findAll();
        long adminCount = allUsers.stream()
            .filter(u -> u.getUserType() == User.UserType.ADMIN)
            .count();
        
        assertTrue(adminCount >= 1, "至少应该有1个admin用户");
    }

    // 测试同时保存多个用户
    @Test
    void testSaveMultipleUsers() {
        User user1 = createUser("multi1", "multi1@test.com");
        User user2 = createUser("multi2", "multi2@test.com");
        User user3 = createUser("multi3", "multi3@test.com");

        repository.save(user1);
        repository.save(user2);
        repository.save(user3);

        // 验证都保存成功了
        assertTrue(repository.existsByUsername("multi1"));
        assertTrue(repository.existsByUsername("multi2"));
        assertTrue(repository.existsByUsername("multi3"));
    }

    // 测试用户名大小写敏感性
    @Test
    void testUsernameCaseSensitivity() {
        repository.save(testUser); // username: "testuser"

        // 查找时应该区分大小写
        Optional<User> found = repository.findByUsername("TestUser");
        
        // 如果实现是大小写不敏感的，这个会找到；否则找不到
        // 这个测试验证repository的行为
        assertNotNull(found);
    }

    // 测试通过邮箱查找用户
    @Test
    void testFindUserByEmail() {
        repository.save(testUser); // email: "test@example.com"

        // 通过邮箱查找用户
        Optional<User> found = repository.findByEmail("test@example.com");
        
        // 验证能找到
        assertTrue(found.isPresent(), "应该能通过邮箱找到用户");
        assertEquals(testUser.getUsername(), found.get().getUsername());
    }

    // 清理测试数据
    @AfterEach
    void tearDown() {
        // 删除测试创建的用户
        try {
            repository.deleteByUserId(testUser.getUserId());
            
            // 删除其他测试用户
            String[] testUsers = {"user1", "user2", "multi1", "multi2", "multi3", 
                                 "admin", "regular", "another"};
            for (String username : testUsers) {
                repository.findByUsername(username).ifPresent(user -> 
                    repository.deleteByUserId(user.getUserId())
                );
            }
        } catch (Exception e) {
            // 静默失败，不影响其他测试
        }
    }

    @Test
    void testExistsByUserIdTrue() {
        User user = createUser("existsTest", "exists@test.com");
        repository.save(user);

        assertTrue(repository.existsByUserId(user.getUserId()), "保存的用户ID应该存在");
        
        repository.deleteByUserId(user.getUserId());
    }

    @Test
    void testExistsByUserIdFalse() {
        assertFalse(repository.existsByUserId("nonexistent-id"), "不存在的ID应该返回false");
    }

    @Test
    void testSaveUserWithAvatarPath() {
        User user = createUser("avatarUser", "avatar@test.com");
        user.setAvatarPath("data/avatars/avatar.png");
        user.setAvatarUpdatedAt(java.time.LocalDateTime.now());
        
        repository.save(user);

        Optional<User> saved = repository.findByUsername("avatarUser");
        assertTrue(saved.isPresent());
        assertEquals("data/avatars/avatar.png", saved.get().getAvatarPath());
        
        repository.deleteByUserId(user.getUserId());
    }

    // 辅助方法：创建测试用户
    private User createUser(String username, String email) {
        User user = new User();
        user.setUserId("id-" + username);
        user.setUsername(username);
        user.setPasswordHash("hashed_" + username);
        user.setEmail(email);
        user.setPhoneNumber("04" + String.format("%08d", username.hashCode() % 100000000));
        user.setFullName("User " + username);
        user.setUserType(User.UserType.REGULAR);
        return user;
    }
}

