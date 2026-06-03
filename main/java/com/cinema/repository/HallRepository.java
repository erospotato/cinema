package com.cinema.repository;

import com.cinema.model.Hall;

import java.util.*;

public class HallRepository implements Repository<Hall, Integer> {
    private final Map<Integer, Hall> store = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Hall save(Hall hall) {
        if (hall.getId() == 0) {
            Hall h = new Hall(nextId++, hall.getName(), hall.getRows(), hall.getColumns());
            store.put(h.getId(), h);
            return h;
        }
        store.put(hall.getId(), hall);
        return hall;
    }

    @Override
    public Optional<Hall> findById(Integer id) { return Optional.ofNullable(store.get(id)); }

    @Override
    public List<Hall> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public void delete(Integer id) { store.remove(id); }

    @Override
    public boolean existsById(Integer id) { return store.containsKey(id); }
}
