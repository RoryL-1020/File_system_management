package com.vsas.repository;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.vsas.model.User;

/**
 * JSON-based UserRepository implementation
 * Stores users in JSON file with hashed passwords
 */
public class JsonUserRepository implements UserRepository {
    private static final Logger logger = LoggerFactory.getLogger(JsonUserRepository.class);
    private static final String USERS_FILE = "data/users.json";
    private static final Gson gson;
    
    static {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
        gson = builder.setPrettyPrinting().create();
    }
    
    // In-memory cache for fast access
    private final Map<String, User> byUsername = new ConcurrentHashMap<>();
    private final Map<String, User> byUserId = new ConcurrentHashMap<>();
    
    public JsonUserRepository() {
        loadUsers();
    }
    
    /**
     * Load users from JSON file
     */
    private void loadUsers() {
        Path filePath = Paths.get(USERS_FILE);
        if (!Files.exists(filePath)) {
            logger.info("Users file does not exist, creating empty repository");
            ensureDirectoryExists();
            return;
        }
        
        try (FileReader reader = new FileReader(filePath.toFile())) {
            Type userListType = new TypeToken<List<UserData>>(){}.getType();
            List<UserData> userDataList = gson.fromJson(reader, userListType);
            
            if (userDataList != null) {
                for (UserData data : userDataList) {
                    User user = data.toUser();
                    byUsername.put(user.getUsername(), user);
                    byUserId.put(user.getUserId(), user);
                }
                logger.info("Loaded {} users from JSON file", userDataList.size());
            }
        } catch (IOException e) {
            logger.error("Failed to load users from JSON file: {}", e.getMessage());
            throw new IllegalStateException("Failed to load users", e);
        }
    }
    
    /**
     * Save users to JSON file
     */
    private void saveUsers() {
        ensureDirectoryExists();
        Path filePath = Paths.get(USERS_FILE);
        
        try (FileWriter writer = new FileWriter(filePath.toFile())) {
            List<UserData> userDataList = new ArrayList<>();
            for (User user : byUserId.values()) {
                userDataList.add(UserData.fromUser(user));
            }
            gson.toJson(userDataList, writer);
            logger.debug("Saved {} users to JSON file", userDataList.size());
        } catch (IOException e) {
            logger.error("Failed to save users to JSON file: {}", e.getMessage());
            throw new IllegalStateException("Failed to save users", e);
        }
    }
    
    private void ensureDirectoryExists() {
        try {
            Path dir = Paths.get(USERS_FILE).getParent();
            if (dir != null) {
                Files.createDirectories(dir);
            }
        } catch (IOException e) {
            logger.error("Failed to create data directory: {}", e.getMessage());
        }
    }
    
    @Override
    public User save(User user) {
        Objects.requireNonNull(user.getUsername(), "username is null");
        Objects.requireNonNull(user.getUserId(), "userId is null");
        byUsername.put(user.getUsername(), user);
        byUserId.put(user.getUserId(), user);
        saveUsers();
        return user;
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(byUsername.get(username));
    }
    
    @Override
    public Optional<User> findByUserId(String userId) {
        return Optional.ofNullable(byUserId.get(userId));
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        return byUserId.values().stream()
                .filter(user -> email != null && email.equals(user.getEmail()))
                .findFirst();
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return byUsername.containsKey(username);
    }
    
    @Override
    public boolean existsByUserId(String userId) {
        return byUserId.containsKey(userId);
    }
    
    @Override
    public List<User> findAll() {
        return new ArrayList<>(byUserId.values());
    }
    
    @Override
    public void deleteByUserId(String userId) {
        User removed = byUserId.remove(userId);
        if (removed != null) {
            byUsername.remove(removed.getUsername());
            saveUsers();
        }
    }
    
    @Override
    public User update(User user) {
        return save(user);
    }
    
    /**
     * Data transfer object for JSON serialization
     */
    private static class UserData {
        String userId;
        String username;
        String passwordHash;  // Already hashed
        String email;
        String phoneNumber;
        String fullName;
        String userType;
        String createdAt;
        String updatedAt;
        String avatarPath;
        String avatarUpdatedAt;
        
        User toUser() {
            User user = new User(userId, username, email, fullName);
            user.setPasswordHash(passwordHash);
            user.setPhoneNumber(phoneNumber);
            user.setUserType(User.UserType.valueOf(userType));
            if (createdAt != null) {
                user.setCreatedAt(LocalDateTime.parse(createdAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }
            if (updatedAt != null) {
                user.setUpdatedAt(LocalDateTime.parse(updatedAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }
            if (avatarPath != null) {
                user.setAvatarPath(avatarPath);
            }
            if (avatarUpdatedAt != null) {
                user.setAvatarUpdatedAt(LocalDateTime.parse(avatarUpdatedAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }
            return user;
        }
        
        static UserData fromUser(User user) {
            UserData data = new UserData();
            data.userId = user.getUserId();
            data.username = user.getUsername();
            data.passwordHash = user.getPasswordHash();  // Store hash, not plain password
            data.email = user.getEmail();
            data.phoneNumber = user.getPhoneNumber();
            data.fullName = user.getFullName();
            data.userType = user.getUserType().name();
            if (user.getCreatedAt() != null) {
                data.createdAt = user.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            if (user.getUpdatedAt() != null) {
                data.updatedAt = user.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            if (user.getAvatarPath() != null) {
                data.avatarPath = user.getAvatarPath();
            }
            if (user.getAvatarUpdatedAt() != null) {
                data.avatarUpdatedAt = user.getAvatarUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            return data;
        }
    }
    
    /**
     * Gson adapter for LocalDateTime serialization
     */
    private static class LocalDateTimeAdapter implements com.google.gson.JsonSerializer<LocalDateTime>, 
                                                         com.google.gson.JsonDeserializer<LocalDateTime> {
        @Override
        public com.google.gson.JsonElement serialize(LocalDateTime src, 
                                                    Type typeOfSrc,
                                                    com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }
        
        @Override
        public LocalDateTime deserialize(com.google.gson.JsonElement json, 
                                       Type typeOfT,
                                       com.google.gson.JsonDeserializationContext context) {
            return LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
    }
}

