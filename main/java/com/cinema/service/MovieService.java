package com.cinema.service;

import com.cinema.model.Movie;
import com.cinema.repository.MovieRepository;

import java.util.List;
import java.util.Optional;

public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public Movie addMovie(String title, String genre, int durationMinutes, String posterUrl, Movie.Status status) {
        Movie movie = new Movie(0, title, genre, durationMinutes, posterUrl, status);
        return movieRepository.save(movie);
    }

    public Movie updateMovie(int id, String title, String genre, int durationMinutes, String posterUrl, Movie.Status status) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found: " + id));
        movie.setTitle(title);
        movie.setGenre(genre);
        movie.setDurationMinutes(durationMinutes);
        movie.setPosterUrl(posterUrl);
        movie.setStatus(status);
        return movieRepository.save(movie);
    }

    public void removeMovie(int id) {
        if (!movieRepository.existsById(id)) {
            throw new IllegalArgumentException("Movie not found: " + id);
        }
        movieRepository.delete(id);
    }

    public Optional<Movie> getMovieById(int id) {
        return movieRepository.findById(id);
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public List<Movie> getNowShowing() {
        return movieRepository.findByStatus(Movie.Status.NOW_SHOWING);
    }

    public List<Movie> getComingSoon() {
        return movieRepository.findByStatus(Movie.Status.COMING_SOON);
    }
}
