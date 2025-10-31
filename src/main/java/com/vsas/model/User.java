package com.vsas.model;

import java.time.LocalDateTime;

public class User {
    private String userId;
    private String username;
    private String passwordHash;
    private String email;
    private String phoneNumber;
    private String fullName;
    private UserType userType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String avatarPath;
    private LocalDateTime avatarUpdatedAt;

    public enum UserType {
        GUEST,
        REGULAR,
        ADMIN
    }

    public User() {
        this.userType = UserType.GUEST;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public User(String userId, String username, String email, String fullName) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.userType = UserType.REGULAR;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isAdmin() {
        return userType == UserType.ADMIN;
    }

    public boolean isGuest() {
        return userType == UserType.GUEST;
    }

    public String getAvatarPath() { return avatarPath; }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
        this.avatarUpdatedAt = LocalDateTime.now();
    }

    public LocalDateTime getAvatarUpdatedAt() { return avatarUpdatedAt; }

    public void setAvatarUpdatedAt(LocalDateTime avatarUpdatedAt)  {
        this.avatarUpdatedAt = avatarUpdatedAt;
    }

    public boolean hasAvatar() {
        return avatarPath != null && !avatarPath.isBlank();
    }
}
