package com.cinema.repository;

import com.cinema.model.Showtime;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ShowtimeRepository implements Repository<Showtime, Integer> {
    private final Map<Integer, Showtime> store = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Showtime save(Showtime showtime) {
        if (showtime.getId() == 0) {
            Showtime s = new Showtime(nextId++, showtime.getMovieId(), showtime.getHallId(),
                    showtime.getDateTime(), showtime.getPrice(), showtime.getVipPrice());
            store.put(s.getId(), s);
            return s;
        }
        store.put(showtime.getId(), showtime);
        return showtime;
    }

    @Override
    public Optional<Showtime> findById(Integer id) { return Optional.ofNullable(store.get(id)); }

    @Override
    public List<Showtime> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public void delete(Integer id) { store.remove(id); }

    @Override
    public boolean existsById(Integer id) { return store.containsKey(id); }

    public List<Showtime> findByMovieId(int movieId) {
        return store.values().stream()
                .filter(s -> s.getMovieId() == movieId)
                .collect(Collectors.toList());
    }

    public List<Showtime> findByMovieAndDate(int movieId, LocalDate date) {
        return store.values().stream()
                .filter(s -> s.getMovieId() == movieId &&
                        s.getDateTime().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }
}
