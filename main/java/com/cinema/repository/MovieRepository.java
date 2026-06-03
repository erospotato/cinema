package com.cinema.repository;

import com.cinema.model.Movie;

import java.util.*;
import java.util.stream.Collectors;

public class MovieRepository implements Repository<Movie, Integer> {
    private final Map<Integer, Movie> store = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Movie save(Movie movie) {
        if (movie.getId() == 0) {
            Movie m = new Movie(nextId++, movie.getTitle(), movie.getGenre(),
                    movie.getDurationMinutes(), movie.getPosterUrl(), movie.getStatus());
            store.put(m.getId(), m);
            return m;
        }
        store.put(movie.getId(), movie);
        return movie;
    }

    @Override
    public Optional<Movie> findById(Integer id) { return Optional.ofNullable(store.get(id)); }

    @Override
    public List<Movie> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public void delete(Integer id) { store.remove(id); }

    @Override
    public boolean existsById(Integer id) { return store.containsKey(id); }

    public List<Movie> findByStatus(Movie.Status status) {
        return store.values().stream()
                .filter(m -> m.getStatus() == status)
                .collect(Collectors.toList());
    }
}
