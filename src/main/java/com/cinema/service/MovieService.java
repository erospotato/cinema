package com.cinema.service;

import com.cinema.model.Movie;
import com.cinema.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public Movie save(Movie movie) { return movieRepository.save(movie); }

    public Optional<Movie> findById(Long id) { return movieRepository.findById(id); }

    public List<Movie> findAll() { return movieRepository.findAll(); }

    public List<Movie> findNowShowing() { return movieRepository.findByStatus(Movie.Status.NOW_SHOWING); }

    public List<Movie> findComingSoon() { return movieRepository.findByStatus(Movie.Status.COMING_SOON); }

    public void delete(Long id) { movieRepository.deleteById(id); }
}