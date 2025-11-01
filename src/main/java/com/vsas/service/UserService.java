package com.vsas.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.vsas.model.User;
import com.vsas.repository.UserRepository;
import com.vsas.utils.PasswordUtils;

/**
 * 用户管理服务层
 * 负责所有跟用户相关的业务逻辑：注册、登录、资料修改、头像管理等
 */
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private UserRepository userRepository;  // 用户数据访问层

    // 构造函数 - 注入repository，便于测试
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }




    /**
     * 注册新用户
     * 流程：验证输入 -> 检查用户名是否重复 -> 检查密码强度 -> 加密密码 -> 保存用户
     */
    public User register(String username, String password, String email, 
                        String phoneNumber, String fullName, String userId) {
        logger.info("Registration method called for username: {}", username);

        // 第一步：基本验证 - 用户名和密码不能为空
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }
        // 第二步：检查用户名是否已被占用
        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists.");
        }
        // 第三步：检查用户ID是否重复（理论上UUID不会重复，但还是检查一下）
        if (userRepository.existsByUserId(userId)) {
            throw new IllegalStateException("User ID already exists.");
        }
        // 第四步：验证密码强度 - 太弱的密码不允许注册
        if (!PasswordUtils.isPasswordStrong(password)) {
            throw new IllegalArgumentException("Password is too weak.");
        }

        // 第五步：加密密码 - 绝对不能明文存储！
        String hash = PasswordUtils.hashPassword(password);
        User user = new User(userId == null ? UUID.randomUUID().toString() : userId,
                username, email, fullName);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(hash);  // 只存储加密后的hash值

        // 第六步：保存到数据库
        User saved = userRepository.save(user);
        logger.info("User {} registered successfully", username);
        return saved;
    }

    /**
     * 用户登录验证
     * 步骤：查找用户 -> 验证密码 -> 返回用户对象
     */
    public User login(String username, String password) {
        logger.info("Login attempt for username: {}", username);

        // 先根据用户名找用户
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }

        // 验证密码是否匹配
        User user = optionalUser.get();
        if (!PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        logger.info("User {} logged in successfully.", username);
        return user;
    }
    
    /**
     * Check if username exists (helper method for MainController)
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    /**
     * Find user by username (helper method for MainController)
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // ==================== US-012: Update User Profile - Kaffa ====================
    
    /**
     * Update user password
     * @param userId User ID
     * @param oldPassword Current password for verification
     * @param newPassword New password
     * @return Updated user
     * @throws IllegalArgumentException if user not found or old password incorrect
     */
    public User updatePassword(String userId, String oldPassword, String newPassword) {
        logger.info("Update password called for userId: {}", userId);
        
        // 参数验证
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (oldPassword == null || oldPassword.isBlank()) {
            throw new IllegalArgumentException("Old password cannot be empty");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("New password cannot be empty");
        }
        
        // 查找用户
        Optional<User> optUser = userRepository.findByUserId(userId);
        if (optUser.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        
        User user = optUser.get();
        
        // 验证旧密码
        if (!PasswordUtils.verifyPassword(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        
        // 验证新密码强度
        if (!PasswordUtils.isPasswordStrong(newPassword)) {
            throw new IllegalArgumentException("New password is too weak. Must contain uppercase, lowercase, digit, and special character.");
        }
        
        // 更新密码
        String newHash = PasswordUtils.hashPassword(newPassword);
        user.setPasswordHash(newHash);
        user.setUpdatedAt(java.time.LocalDateTime.now());
        
        User updated = userRepository.save(user);
        logger.info("Password updated successfully for user: {}", userId);
        return updated;
    }
    
    /**
     * Update user email
     * @param userId User ID
     * @param newEmail New email address
     * @return Updated user
     * @throws IllegalArgumentException if email format invalid or already exists
     */
    public User updateEmail(String userId, String newEmail) {
        logger.info("Update email called for userId: {}", userId);
        
        // 参数验证
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (newEmail == null || newEmail.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        
        // 验证email格式
        if (!com.vsas.utils.ValidationUtils.isValidEmail(newEmail)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        // 查找用户
        Optional<User> optUser = userRepository.findByUserId(userId);
        if (optUser.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        
        User user = optUser.get();
        
        // 检查email是否已被其他用户使用
        Optional<User> existingUser = userRepository.findByEmail(newEmail);
        if (existingUser.isPresent() && !existingUser.get().getUserId().equals(userId)) {
            throw new IllegalStateException("Email already in use by another user");
        }
        
        // 更新email
        user.setEmail(newEmail);
        user.setUpdatedAt(java.time.LocalDateTime.now());
        
        User updated = userRepository.save(user);
        logger.info("Email updated successfully for user: {}", userId);
        return updated;
    }
    
    /**
     * Update user phone number
     * @param userId User ID
     * @param newPhone New phone number
     * @return Updated user
     * @throws IllegalArgumentException if phone format invalid
     */
    public User updatePhone(String userId, String newPhone) {
        logger.info("Update phone called for userId: {}", userId);
        
        // 参数验证
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (newPhone == null || newPhone.isBlank()) {
            throw new IllegalArgumentException("Phone cannot be empty");
        }
        
        // 验证phone格式
        if (!com.vsas.utils.ValidationUtils.isValidPhone(newPhone)) {
            throw new IllegalArgumentException("Invalid phone format");
        }
        
        // 查找用户
        Optional<User> optUser = userRepository.findByUserId(userId);
        if (optUser.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        
        User user = optUser.get();
        
        // 更新phone
        user.setPhoneNumber(newPhone);
        user.setUpdatedAt(java.time.LocalDateTime.now());
        
        User updated = userRepository.save(user);
        logger.info("Phone updated successfully for user: {}", userId);
        return updated;
    }
    
    /**
     * Update user full name
     * @param userId User ID
     * @param newFullName New full name
     * @return Updated user
     * @throws IllegalArgumentException if user not found
     */
    public User updateFullName(String userId, String newFullName) {
        logger.info("Update full name called for userId: {}", userId);
        
        // 参数验证
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (newFullName == null || newFullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }
        
        // 查找用户
        Optional<User> optUser = userRepository.findByUserId(userId);
        if (optUser.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        
        User user = optUser.get();
        
        // 更新full name
        user.setFullName(newFullName);
        user.setUpdatedAt(java.time.LocalDateTime.now());
        
        User updated = userRepository.save(user);
        logger.info("Full name updated successfully for user: {}", userId);
        return updated;
    }

    /**
     * Get all users (admin only)
     * To be implemented in Sprint 3 by Rory
     */
    public List<User> getAllUsers() {
        logger.info("Get all users called");
        throw new UnsupportedOperationException("Admin feature - Sprint 3");
    }

    // ==================== US-004: Admin Management - Rory ====================

    /**
     * Create an Admin user (Bootstrap version - for seeding only)
     * WARNING: Use only during system bootstrap where no admin exists yet.
     */
    public User createAdminUser(String username, String password, String email,
                                String phoneNumber, String fullName, String userId) {
        logger.info("[Bootstrap] Creating admin user: {}", username);

        // Reuse validations from register
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists.");
        }
        String finalUserId = (userId == null || userId.isBlank()) ? java.util.UUID.randomUUID().toString() : userId;
        if (userRepository.existsByUserId(finalUserId)) {
            throw new IllegalStateException("User ID already exists.");
        }
        if (!PasswordUtils.isPasswordStrong(password)) {
            throw new IllegalArgumentException("Password is too weak.");
        }

        String hash = PasswordUtils.hashPassword(password);
        User user = new User(finalUserId, username, email, fullName);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(hash);
        user.setUserType(User.UserType.ADMIN);
        return userRepository.save(user);
    }

    /**
     * Create an Admin user (authorized by an existing admin)
     */
    public User createAdminUser(String username, String password, String email,
                                String phoneNumber, String fullName, String userId,
                                String adminId) {
        logger.info("Create admin user called by: {}", adminId);
        User admin = userRepository.findByUserId(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
        if (!admin.isAdmin()) {
            throw new IllegalStateException("Only admin can create admin user");
        }
        return createAdminUser(username, password, email, phoneNumber, fullName, userId);
    }

    /**
     * Admin creates a regular user account on behalf of others
     */
    public User createUserByAdmin(String username, String password, String email,
                                  String phoneNumber, String fullName, String userId,
                                  String adminId) {
        logger.info("Create user by admin called by: {} for username: {}", adminId, username);
        User admin = userRepository.findByUserId(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
        if (!admin.isAdmin()) {
            throw new IllegalStateException("Only admin can create users");
        }

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists.");
        }
        String finalUserId = (userId == null || userId.isBlank()) ? java.util.UUID.randomUUID().toString() : userId;
        if (userRepository.existsByUserId(finalUserId)) {
            throw new IllegalStateException("User ID already exists.");
        }
        if (!PasswordUtils.isPasswordStrong(password)) {
            throw new IllegalArgumentException("Password is too weak.");
        }

        String hash = PasswordUtils.hashPassword(password);
        User user = new User(finalUserId, username, email, fullName);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(hash);
        user.setUserType(User.UserType.REGULAR);
        return userRepository.save(user);
    }

    /**
     * Delete a user (admin only). Admin cannot delete themself.
     */
    public void deleteUser(String targetUserId, String adminId) {
        logger.info("Delete user called. target: {}, by admin: {}", targetUserId, adminId);
        if (targetUserId == null || targetUserId.isBlank()) {
            throw new IllegalArgumentException("Target user ID cannot be empty");
        }
        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException("Admin ID cannot be empty");
        }

        User admin = userRepository.findByUserId(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
        if (!admin.isAdmin()) {
            throw new IllegalStateException("Only admin can delete users");
        }
        if (adminId.equals(targetUserId)) {
            throw new IllegalStateException("Admin cannot delete themselves");
        }

        // Ensure target exists
        userRepository.findByUserId(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        userRepository.deleteByUserId(targetUserId);
    }

    /**
     * System-level stats. Currently includes user count only.
     * Scroll-related stats will be added when ScrollService exposes them.
     */
    public java.util.Map<String, Object> getSystemStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        List<User> all = userRepository.findAll();
        stats.put("totalUsers", all.size());
        // Placeholders for future expansion
        stats.put("totalScrolls", 0);
        stats.put("totalDownloads", 0);
        return stats;
    }

    /**
     * Admin-only: get all users. Keeps existing getAllUsers() placeholder intact for tests.
     */
    public List<User> getAllUsersForAdmin(String adminId) {
        logger.info("Get all users (admin) called by: {}", adminId);
        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException("Admin ID cannot be empty");
        }
        User admin = userRepository.findByUserId(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
        if (!admin.isAdmin()) {
            throw new IllegalStateException("Only admin can view all users");
        }
        return userRepository.findAll();
    }

    public User uploadAvatar(String userId, String imagePath) throws IOException {
        logger.info("Upload avatar called for userId: {}", userId);

        // 查找用户
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // 上传头像 (AvatarUtils 会验证文件)
        String avatarPath = com.vsas.utils.AvatarUtils.uploadAvatar(userId, imagePath);

        // 更新用户头像路径
        user.setAvatarPath(avatarPath);
        user.setUpdatedAt(java.time.LocalDateTime.now());

        // 保存更新
        User updated = userRepository.update(user);
        logger.info("Avatar uploaded successfully for userId: {}", userId);

        return updated;
    }


    public String getAvatarInfo(String userId) {
        logger.info("Get avatar info called for userId: {}", userId);

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (!user.hasAvatar()) {
            return "No avatar set for this user.";
        }

        return com.vsas.utils.AvatarUtils.getAvatarInfo(user.getAvatarPath());
    }


    public String previewAvatar(String userId, int width, int height) {
        logger.info("Preview avatar called for userId: {}", userId);

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (!user.hasAvatar()) {
            return "No avatar to preview.";
        }

        return com.vsas.utils.AvatarUtils.generateAsciiArt(user.getAvatarPath(), width, height);
    }


    public User deleteAvatar(String userId) {
        logger.info("Delete avatar called for userId: {}", userId);

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (user.hasAvatar()) {
            // 删除文件
            com.vsas.utils.AvatarUtils.deleteAvatar(user.getAvatarPath());

            // 清除用户的头像路径
            user.setAvatarPath(null);
            user.setAvatarUpdatedAt(null);
            user.setUpdatedAt(java.time.LocalDateTime.now());

            user = userRepository.update(user);
            logger.info("Avatar deleted successfully for userId: {}", userId);
        }

        return user;
    }


    public boolean hasAvatar(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElse(null);
        return user != null && user.hasAvatar();
    }
    
    /**
     * Promote a regular user to admin (admin only)
     */
    public User promoteToAdmin(String targetUserId, String adminId) {
        logger.info("Promote to admin called. target: {}, by admin: {}", targetUserId, adminId);
        
        if (targetUserId == null || targetUserId.isBlank()) {
            throw new IllegalArgumentException("Target user ID cannot be empty");
        }
        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException("Admin ID cannot be empty");
        }
        
        // Verify admin
        User admin = userRepository.findByUserId(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
        if (!admin.isAdmin()) {
            throw new IllegalStateException("Only admin can promote users to admin");
        }
        
        // Find target user
        User targetUser = userRepository.findByUserId(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));
        
        // Check if already admin
        if (targetUser.isAdmin()) {
            throw new IllegalStateException("User is already an admin");
        }
        
        // Promote to admin
        targetUser.setUserType(User.UserType.ADMIN);
        targetUser.setUpdatedAt(java.time.LocalDateTime.now());
        
        User updated = userRepository.save(targetUser);
        logger.info("User {} promoted to admin by {}", targetUserId, adminId);
        return updated;
    }
}
