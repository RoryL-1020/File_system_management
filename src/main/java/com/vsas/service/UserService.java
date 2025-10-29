package com.vsas.service;

import com.vsas.model.User;
import com.vsas.repository.UserRepository;
import com.vsas.utils.PasswordUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for user management operations
 * To be implemented by team members during Sprint 1
 */
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }




    /**
     * Register a new user
     * To be implemented by Scrum Master
     */
    public User register(String username, String password, String email, 
                        String phoneNumber, String fullName, String userId) {
        logger.info("Registration method called for username: {}", username);

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists.");
        }
        if (userRepository.existsByUserId(userId)) {
            throw new IllegalStateException("User ID already exists.");
        }
        if (!PasswordUtils.isPasswordStrong(password)) {
            throw new IllegalArgumentException("Password is too weak.");
        }

        String hash = PasswordUtils.hashPassword(password);
        User user = new User(userId == null ? UUID.randomUUID().toString() : userId,
                username, email, fullName);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(hash);

        User saved = userRepository.save(user);
        logger.info("User {} registered successfully", username);
        return saved;
    }

    /**
     * Login user with credentials
     * To be implemented by Developer
     */
    public User login(String username, String password) {
        logger.info("Login attempt for username: {}", username);

        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }

        User user = optionalUser.get();
        if (!PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        logger.info("User {} logged in successfully.", username);
        return user;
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
}
