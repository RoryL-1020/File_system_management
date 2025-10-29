package com.vsas.repository;

import com.vsas.model.User;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepository implements UserRepository {

    // username->user
    private final Map<String, User> byUsername = new ConcurrentHashMap<>();
    // userId->user
    private final Map<String, User> byUserId = new ConcurrentHashMap<>();

    @Override
    public User save(User user) {
        Objects.requireNonNull(user.getUsername(), "username is null");
        Objects.requireNonNull(user.getUserId(), "userId is null");
        byUsername.put(user.getUsername(), user);
        byUserId.put(user.getUserId(), user);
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
        }
    }

    @Override
    public User update(User user) {
        return save(user);
    }
}
