package com.vsas.service;

import com.vsas.model.User;
import com.vsas.repository.UserRepository;
import com.vsas.utils.PasswordUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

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
        
        throw new UnsupportedOperationException("Registration not yet implemented - Scrum Master task");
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
        
        throw new UnsupportedOperationException("Login not yet implemented - Developer task");
    }

    /**
     * Update user profile
     * To be implemented in Sprint 2
     */
    public User updateProfile(String userId, User updatedUser) {
        logger.info("Update profile for userId: {}", userId);
        throw new UnsupportedOperationException("Profile update - Sprint 2 feature");
    }

    /**
     * Get all users (admin only)
     * To be implemented in Sprint 3
     */
    public List<User> getAllUsers() {
        logger.info("Get all users called");
        throw new UnsupportedOperationException("Admin feature - Sprint 3");
    }
}
