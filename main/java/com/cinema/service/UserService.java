package com.cinema.service;

import com.cinema.model.User;
import com.cinema.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> getUserById(int id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateProfile(int id, String name, String email) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        // Check email uniqueness (skip if same user)
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (existing.getId() != id)
                throw new IllegalArgumentException("Email already in use: " + email);
        });
        user.setName(name);
        user.setEmail(email);
        return userRepository.save(user);
    }

    public void changePassword(int id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        user.setPassword(Integer.toHexString(newPassword.hashCode()));
        userRepository.save(user);
    }

    public void deleteUser(int id) {
        if (!userRepository.existsById(id))
            throw new IllegalArgumentException("User not found: " + id);
        userRepository.delete(id);
    }

    public void addPoints(int userId, int points) {
        userRepository.findById(userId).ifPresent(u -> {
            u.addLoyaltyPoints(points);
            userRepository.save(u);
        });
    }

    public void deductPoints(int userId, int points) {
        userRepository.findById(userId).ifPresent(u -> {
            u.deductLoyaltyPoints(points);
            userRepository.save(u);
        });
    }
}
