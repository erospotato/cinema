package com.cinema.repository;

import com.cinema.model.Seat;

import java.util.*;
import java.util.stream.Collectors;

public class SeatRepository implements Repository<Seat, Integer> {
    private final Map<Integer, Seat> store = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Seat save(Seat seat) {
        if (seat.getId() == 0) {
            Seat s = new Seat(nextId++, seat.getHallId(), seat.getRowLabel(), seat.getNumber(), seat.getType());
            s.setStatus(seat.getStatus());
            store.put(s.getId(), s);
            return s;
        }
        store.put(seat.getId(), seat);
        return seat;
    }

    @Override
    public Optional<Seat> findById(Integer id) { return Optional.ofNullable(store.get(id)); }

    @Override
    public List<Seat> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public void delete(Integer id) { store.remove(id); }

    @Override
    public boolean existsById(Integer id) { return store.containsKey(id); }

    public List<Seat> findByHallId(int hallId) {
        return store.values().stream()
                .filter(s -> s.getHallId() == hallId)
                .collect(Collectors.toList());
    }

    public List<Seat> findAvailableByHallId(int hallId) {
        return store.values().stream()
                .filter(s -> s.getHallId() == hallId && s.isAvailable())
                .collect(Collectors.toList());
    }

    public Optional<Seat> findByHallAndCode(int hallId, String code) {
        return store.values().stream()
                .filter(s -> s.getHallId() == hallId && s.getCode().equalsIgnoreCase(code))
                .findFirst();
    }
}
