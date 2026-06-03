package com.cinema.service;

import com.cinema.model.User;
import com.cinema.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String name, String email, String password) {
        if (userRepository.existsByEmail(email))
            throw new IllegalArgumentException("Email already registered.");
        User user = new User(name, email, passwordEncoder.encode(password), User.Role.USER);
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateProfile(Long id, String name, String email) {
        User user = userRepository.findById(id).orElseThrow();
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(id))
                throw new IllegalArgumentException("Email already in use.");
        });
        user.setName(name);
        user.setEmail(email);
        return userRepository.save(user);
    }

    public void addPoints(Long userId, int pts) {
        userRepository.findById(userId).ifPresent(u -> {
            u.addPoints(pts);
            userRepository.save(u);
        });
    }

    public void deductPoints(Long userId, int pts) {
        userRepository.findById(userId).ifPresent(u -> {
            u.deductPoints(pts);
            userRepository.save(u);
        });
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}