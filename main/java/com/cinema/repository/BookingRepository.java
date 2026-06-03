package com.cinema.repository;

import com.cinema.model.Booking;

import java.util.*;
import java.util.stream.Collectors;

public class BookingRepository implements Repository<Booking, Integer> {
    private final Map<Integer, Booking> store = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Booking save(Booking booking) {
        if (booking.getId() == 0) {
            Booking b = new Booking(nextId++, booking.getUserId(), booking.getShowtimeId(),
                    booking.getSeatIds(), booking.getTotalPrice());
            store.put(b.getId(), b);
            return b;
        }
        store.put(booking.getId(), booking);
        return booking;
    }

    @Override
    public Optional<Booking> findById(Integer id) { return Optional.ofNullable(store.get(id)); }

    @Override
    public List<Booking> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public void delete(Integer id) { store.remove(id); }

    @Override
    public boolean existsById(Integer id) { return store.containsKey(id); }

    public List<Booking> findByUserId(int userId) {
        return store.values().stream()
                .filter(b -> b.getUserId() == userId)
                .collect(Collectors.toList());
    }

    public List<Booking> findByShowtimeId(int showtimeId) {
        return store.values().stream()
                .filter(b -> b.getShowtimeId() == showtimeId)
                .collect(Collectors.toList());
    }

    public List<Booking> findActive() {
        return store.values().stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED)
                .collect(Collectors.toList());
    }
}
