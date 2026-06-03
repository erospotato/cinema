package com.cinema.service;

import com.cinema.model.Showtime;
import com.cinema.repository.ShowtimeRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ShowtimeService {
    private final ShowtimeRepository showtimeRepository;

    public ShowtimeService(ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }

    public Showtime addShowtime(int movieId, int hallId, LocalDateTime dateTime, double price, double vipPrice) {
        Showtime s = new Showtime(0, movieId, hallId, dateTime, price, vipPrice);
        return showtimeRepository.save(s);
    }

    public Showtime updateShowtime(int id, LocalDateTime dateTime, double price, double vipPrice) {
        Showtime s = showtimeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Showtime not found: " + id));
        s.setDateTime(dateTime);
        s.setPrice(price);
        s.setVipPrice(vipPrice);
        return showtimeRepository.save(s);
    }

    public void removeShowtime(int id) {
        if (!showtimeRepository.existsById(id)) throw new IllegalArgumentException("Showtime not found: " + id);
        showtimeRepository.delete(id);
    }

    public Optional<Showtime> getShowtimeById(int id) {
        return showtimeRepository.findById(id);
    }

    public List<Showtime> getAllShowtimes() {
        return showtimeRepository.findAll();
    }

    public List<Showtime> getShowtimesForMovie(int movieId) {
        return showtimeRepository.findByMovieId(movieId);
    }

    public List<Showtime> getShowtimesForMovieOnDate(int movieId, LocalDate date) {
        return showtimeRepository.findByMovieAndDate(movieId, date);
    }
}
