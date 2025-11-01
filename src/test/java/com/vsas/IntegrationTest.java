package com.vsas;

import com.vsas.model.User;
import com.vsas.model.Scroll;
import com.vsas.repository.*;
import com.vsas.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 集成测试 - 测试多个组件协同工作的情况
 * 这个测试能覆盖更多实际使用场景的代码路径
 */
class IntegrationTest {

    private UserService userService;
    private ScrollService scrollService;
    
    @BeforeEach
    void setUp() {
        // 使用真实的repository实现（InMemory）
        UserRepository userRepo = new InMemoryUserRepository();
        ScrollRepository scrollRepo = new InMemoryScrollRepository();
        
        userService = new UserService(userRepo);
        scrollService = new ScrollService(scrollRepo);
    }

    @Test
    void testCompleteUserRegistrationAndLoginFlow() {
        // 场景：用户注册 -> 登录 -> 修改资料
        
        // 1. 注册新用户
        User newUser = userService.register(
            "integrationUser",
            "Integration123!",
            "integration@test.com",
            "0412345678",
            "Integration Test User",
            java.util.UUID.randomUUID().toString()
        );
        
        assertNotNull(newUser);
        assertEquals("integrationUser", newUser.getUsername());
        
        // 2. 登录
        User loggedIn = userService.login("integrationUser", "Integration123!");
        assertNotNull(loggedIn);
        assertEquals(newUser.getUserId(), loggedIn.getUserId());
        
        // 3. 修改用户资料
        User updated = userService.updateFullName(newUser.getUserId(), "Updated Name");
        assertEquals("Updated Name", updated.getFullName());
    }

    @Test
    void testCompleteScrollUploadAndSearchFlow(@TempDir Path tempDir) throws IOException {
        // 场景：上传scroll -> 搜索scroll -> 更新scroll -> 删除scroll
        
        // 1. 先创建一个用户
        User user = userService.register(
            "scrollUser",
            "ScrollUser123!",
            "scroll@test.com",
            "0487654321",
            "Scroll Test User",
            java.util.UUID.randomUUID().toString()
        );
        
        // 2. 创建测试文件并上传scroll
        Path testFile = tempDir.resolve("integration-scroll.txt");
        Files.writeString(testFile, "This is integration test scroll content");
        
        Scroll uploaded = scrollService.uploadScroll(
            "Integration Scroll",
            user.getUserId(),
            testFile.toString(),
            0L
        );
        
        assertNotNull(uploaded);
        assertEquals("Integration Scroll", uploaded.getScrollName());
        
        // 3. 搜索scroll
        java.util.List<Scroll> found = scrollService.searchScrolls(
            "Integration",
            null,
            user.getUserId(),
            null,
            null
        );
        
        assertEquals(1, found.size());
        assertEquals(uploaded.getScrollId(), found.get(0).getScrollId());
        
        // 4. 更新scroll名称
        Scroll updated = scrollService.updateScroll(
            uploaded.getScrollId(),
            "Updated Integration Scroll",
            user.getUserId()
        );
        
        assertEquals("Updated Integration Scroll", updated.getScrollName());
        
        // 5. 获取scroll详情
        java.util.Optional<Scroll> details = scrollService.getScrollById(uploaded.getScrollId());
        assertTrue(details.isPresent());
        
        // 6. 删除scroll
        scrollService.deleteScroll(uploaded.getScrollId(), user.getUserId());
        
        // 验证删除成功
        java.util.Optional<Scroll> deleted = scrollService.getScrollById(uploaded.getScrollId());
        assertFalse(deleted.isPresent());
    }

    @Test
    void testMultipleUsersAndScrollsIsolation(@TempDir Path tempDir) throws IOException {
        // 测试多用户环境下的数据隔离
        
        // 创建用户1
        User user1 = userService.register(
            "user1",
            "User1Password!",
            "user1@test.com",
            "0411111111",
            "User One",
            java.util.UUID.randomUUID().toString()
        );
        
        // 创建用户2
        User user2 = userService.register(
            "user2",
            "User2Password!",
            "user2@test.com",
            "0422222222",
            "User Two",
            java.util.UUID.randomUUID().toString()
        );
        
        // 用户1上传scroll
        Path file1 = tempDir.resolve("user1-scroll.txt");
        Files.writeString(file1, "User 1 content");
        Scroll scroll1 = scrollService.uploadScroll("User1 Scroll", user1.getUserId(), file1.toString(), 0L);
        
        // 用户2上传scroll
        Path file2 = tempDir.resolve("user2-scroll.txt");
        Files.writeString(file2, "User 2 content");
        Scroll scroll2 = scrollService.uploadScroll("User2 Scroll", user2.getUserId(), file2.toString(), 0L);
        
        // 验证每个用户只能看到自己的scrolls
        java.util.List<Scroll> user1Scrolls = scrollService.getScrollsByUploader(user1.getUserId());
        java.util.List<Scroll> user2Scrolls = scrollService.getScrollsByUploader(user2.getUserId());
        
        assertEquals(1, user1Scrolls.size());
        assertEquals(1, user2Scrolls.size());
        assertEquals(scroll1.getScrollId(), user1Scrolls.get(0).getScrollId());
        assertEquals(scroll2.getScrollId(), user2Scrolls.get(0).getScrollId());
    }

    @Test
    void testScrollStatsAndMetadata(@TempDir Path tempDir) throws IOException {
        // 测试scroll统计和元数据功能
        
        User user = userService.register(
            "statsUser",
            "StatsUser123!",
            "stats@test.com",
            "0433333333",
            "Stats User",
            java.util.UUID.randomUUID().toString()
        );
        
        Path testFile = tempDir.resolve("stats-scroll.txt");
        Files.writeString(testFile, "Stats test content");
        
        Scroll scroll = scrollService.uploadScroll("Stats Scroll", user.getUserId(), testFile.toString(), 0L);
        
        // 获取scroll统计信息
        java.util.Map<String, Object> stats = scrollService.getScrollStats(scroll.getScrollId());
        assertNotNull(stats);
        assertTrue(stats.containsKey("scrollId"));
        assertEquals(scroll.getScrollId(), stats.get("scrollId"));
        
        // 获取所有scrolls的统计
        java.util.List<java.util.Map<String, Object>> allStats = scrollService.getAllScrollStats();
        assertNotNull(allStats);
        assertTrue(allStats.size() >= 1);
    }

    @Test
    void testAdminUserCreationAndManagement() {
        // 测试admin用户创建和管理功能
        
        // 创建第一个admin（使用特殊方法，不需要现有admin）
        User firstAdmin = userService.createAdminUser(
            "firstadmin",
            "FirstAdmin123!",
            "first@admin.com",
            "0400000000",
            "First Admin",
            java.util.UUID.randomUUID().toString()
        );
        
        assertNotNull(firstAdmin);
        assertTrue(firstAdmin.isAdmin());
        
        // 第一个admin创建新用户
        User regularUser = userService.createUserByAdmin(
            "managedUser",
            "ManagedUser123!",
            "managed@test.com",
            "0444444444",
            "Managed User",
            java.util.UUID.randomUUID().toString(),
            firstAdmin.getUserId()
        );
        
        assertNotNull(regularUser);
        assertFalse(regularUser.isAdmin());
        
        // admin提升普通用户为admin
        User promoted = userService.promoteToAdmin(regularUser.getUserId(), firstAdmin.getUserId());
        assertNotNull(promoted);
        assertTrue(promoted.isAdmin());
        
        // admin查看所有用户
        java.util.List<User> allUsers = userService.getAllUsersForAdmin(firstAdmin.getUserId());
        assertNotNull(allUsers);
        assertTrue(allUsers.size() >= 2);
    }

    @Test
    void testScrollPreviewAndDownload(@TempDir Path tempDir) throws IOException {
        // 测试scroll预览和下载功能
        
        User user = userService.register(
            "previewUser",
            "PreviewUser123!",
            "preview@test.com",
            "0455555555",
            "Preview User",
            java.util.UUID.randomUUID().toString()
        );
        
        // 创建多行文本文件
        Path sourceFile = tempDir.resolve("preview-source.txt");
        StringBuilder content = new StringBuilder();
        for (int i = 1; i <= 20; i++) {
            content.append("Line ").append(i).append(": This is test content\n");
        }
        Files.writeString(sourceFile, content.toString());
        
        // 上传scroll
        Scroll scroll = scrollService.uploadScroll(
            "Preview Test Scroll",
            user.getUserId(),
            sourceFile.toString(),
            0L
        );
        
        // 预览scroll
        String preview = scrollService.previewScroll(scroll.getScrollId(), 10, 500);
        assertNotNull(preview);
        assertTrue(preview.contains("Preview of Scroll"));
        
        // 下载scroll
        Path downloadTarget = tempDir.resolve("downloaded-scroll.txt");
        scrollService.downloadScroll(scroll.getScrollId(), user.getUserId(), downloadTarget.toString());
        
        // 验证下载成功
        assertTrue(Files.exists(downloadTarget));
        assertTrue(Files.size(downloadTarget) > 0);
        
        // 验证下载次数增加
        java.util.Optional<Scroll> afterDownload = scrollService.getScrollById(scroll.getScrollId());
        assertTrue(afterDownload.isPresent());
        assertEquals(1, afterDownload.get().getDownloadCount());
    }

    @Test
    void testScrollSearchWithMultipleCriteria(@TempDir Path tempDir) throws IOException {
        // 测试多条件搜索功能
        
        User user = userService.register(
            "searchUser",
            "SearchUser123!",
            "search@test.com",
            "0466666666",
            "Search User",
            java.util.UUID.randomUUID().toString()
        );
        
        // 创建多个scrolls
        Path file1 = tempDir.resolve("ancient-wisdom.txt");
        Files.writeString(file1, "Ancient wisdom content");
        Scroll scroll1 = scrollService.uploadScroll("Ancient Wisdom", user.getUserId(), file1.toString(), 0L);
        
        Path file2 = tempDir.resolve("modern-knowledge.txt");
        Files.writeString(file2, "Modern knowledge content");
        Scroll scroll2 = scrollService.uploadScroll("Modern Knowledge", user.getUserId(), file2.toString(), 0L);
        
        // 按名称搜索
        java.util.List<Scroll> byName = scrollService.searchScrolls("Ancient", null, null, null, null);
        assertTrue(byName.size() >= 1);
        assertTrue(byName.stream().anyMatch(s -> s.getScrollName().contains("Ancient")));
        
        // 按上传者搜索
        java.util.List<Scroll> byUploader = scrollService.searchScrolls(null, null, user.getUserId(), null, null);
        assertTrue(byUploader.size() >= 2);
        
        // 组合搜索
        java.util.List<Scroll> combined = scrollService.searchScrolls("Modern", null, user.getUserId(), null, null);
        assertTrue(combined.size() >= 1);
    }

    @Test
    void testUserProfileUpdateFlow() {
        // 测试完整的用户资料更新流程
        User user = userService.register(
            "profileUser",
            "ProfileUser123!",
            "profile@test.com",
            "0477777777",
            "Profile User",
            java.util.UUID.randomUUID().toString()
        );

        // 更新邮箱
        User afterEmail = userService.updateEmail(user.getUserId(), "newemail@test.com");
        assertEquals("newemail@test.com", afterEmail.getEmail());

        // 更新电话
        User afterPhone = userService.updatePhone(user.getUserId(), "0488888888");
        assertEquals("0488888888", afterPhone.getPhoneNumber());

        // 更新全名
        User afterName = userService.updateFullName(user.getUserId(), "Updated Profile User");
        assertEquals("Updated Profile User", afterName.getFullName());

        // 验证所有更新都生效
        java.util.Optional<User> finalUser = userService.findByUsername("profileUser");
        assertTrue(finalUser.isPresent());
        assertEquals("newemail@test.com", finalUser.get().getEmail());
        assertEquals("0488888888", finalUser.get().getPhoneNumber());
        assertEquals("Updated Profile User", finalUser.get().getFullName());
    }

    @Test
    void testSystemStatsGathering() {
        // 测试系统统计信息收集
        
        // 创建几个不同类型的用户
        User regular1 = userService.register("reg1", "Regular123!", "reg1@test.com", "0411111111", "Reg 1", java.util.UUID.randomUUID().toString());
        User regular2 = userService.register("reg2", "Regular234!", "reg2@test.com", "0422222222", "Reg 2", java.util.UUID.randomUUID().toString());
        User admin = userService.createAdminUser("sysadmin", "SysAdmin123!", "admin@test.com", "0499999999", "System Admin", java.util.UUID.randomUUID().toString());

        // 获取系统统计
        java.util.Map<String, Object> stats = userService.getSystemStats();
        
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalUsers"));
        assertTrue((int)stats.get("totalUsers") >= 3);
    }

    @Test
    void testScrollMetadataAndPreview(@TempDir Path tempDir) throws IOException {
        // 测试scroll元数据和预览的完整流程
        
        User user = userService.register("metaUser", "MetaUser123!", "meta@test.com", "0455555555", "Meta User", java.util.UUID.randomUUID().toString());
        
        // 创建包含元数据的文件
        Path testFile = tempDir.resolve("metadata-test.txt");
        StringBuilder content = new StringBuilder();
        content.append("Title: Test Document\n");
        content.append("Author: Test Author\n");
        content.append("Date: 2025-01-01\n");
        content.append("\n");
        for (int i = 1; i <= 50; i++) {
            content.append("Paragraph ").append(i).append(": Lorem ipsum dolor sit amet.\n");
        }
        Files.writeString(testFile, content.toString());
        
        // 上传scroll
        Scroll scroll = scrollService.uploadScroll("Document with Metadata", user.getUserId(), testFile.toString(), 0L);
        
        // 获取元数据
        String metadata = scrollService.getScrollMetadata(scroll.getScrollId());
        assertNotNull(metadata);
        assertTrue(metadata.contains("Scroll ID"));
        assertTrue(metadata.contains("Document with Metadata"));
        
        // 预览scroll
        String preview = scrollService.previewScroll(scroll.getScrollId(), 15, 1000);
        assertNotNull(preview);
        assertTrue(preview.contains("Preview of Scroll"));
        assertTrue(preview.contains("Title: Test Document") || preview.contains("Paragraph"));
        
        // 获取所有scrolls列表
        java.util.List<Scroll> allScrolls = scrollService.viewAllScrolls();
        assertTrue(allScrolls.size() >= 1);
    }
}

