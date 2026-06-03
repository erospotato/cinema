package com.cinema.repository;

import com.cinema.model.User;

import java.util.*;

public class UserRepository implements Repository<User, Integer> {
    private final Map<Integer, User> store = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public User save(User user) {
        if (user.getId() == 0) {
            // Use reflection-free approach: recreate with assigned id
            User newUser = new User(nextId++, user.getName(), user.getEmail(),
                    user.getPassword(), user.getRole());
            store.put(newUser.getId(), newUser);
            return newUser;
        }
        store.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(Integer id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(Integer id) {
        return store.containsKey(id);
    }

    public Optional<User> findByEmail(String email) {
        return store.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }
}
