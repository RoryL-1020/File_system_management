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

    public UserService() {
        // TODO: Initialize repository (to be implemented by Developer)
    }

    /**
     * Register a new user
     * To be implemented by Scrum Master
     */
    public User register(String username, String password, String email, 
                        String phoneNumber, String fullName, String userId) {
        logger.info("Registration method called for username: {}", username);
        
        // TODO: Implement registration logic
        // 1. Validate input data
        // 2. Check if username/userId already exists
        // 3. Hash password using PasswordUtils
        // 4. Create new User object
        // 5. Save to repository
        // 6. Return created user
        
        throw new UnsupportedOperationException("Registration not yet implemented - Scrum Master task");
    }

    /**
     * Login user with credentials
     * To be implemented by Developer
     */
    public User login(String username, String password) {
        logger.info("Login attempt for username: {}", username);
        
        // TODO: Implement login logic
        // 1. Find user by username
        // 2. Verify password using PasswordUtils
        // 3. Create session
        // 4. Return user object
        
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
