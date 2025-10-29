package com.vsas.repository;

import com.vsas.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User data operations
 * To be implemented by Developer during Sprint 1
 */
public interface UserRepository {
    
    /**
     * Save a new user or update existing user
     */
    User save(User user);
    
    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by userId
     */
    Optional<User> findByUserId(String userId);
    
    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if userId exists
     */
    boolean existsByUserId(String userId);
    
    /**
     * Get all users
     */
    List<User> findAll();
    
    /**
     * Delete user by userId
     */
    void deleteByUserId(String userId);
    
    /**
     * Update user
     */
    User update(User user);
}
