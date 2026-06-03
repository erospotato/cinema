package com.cinema.service;

import com.cinema.model.Movie;
import com.cinema.model.Showtime;
import com.cinema.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;

    public ShowtimeService(ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }

    public Showtime save(Showtime showtime) { return showtimeRepository.save(showtime); }

    public Optional<Showtime> findById(Long id) { return showtimeRepository.findById(id); }

    public List<Showtime> findAll() { return showtimeRepository.findAll(); }

    public List<Showtime> findByMovie(Movie movie) { return showtimeRepository.findByMovie(movie); }

    public List<Showtime> findUpcomingByMovieId(Long movieId) {
        return showtimeRepository.findUpcomingByMovieId(movieId);
    }

    public void delete(Long id) { showtimeRepository.deleteById(id); }
}