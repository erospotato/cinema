package com.cinema.repository;

import com.cinema.model.Movie;
import com.cinema.model.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    List<Showtime> findByMovie(Movie movie);
    List<Showtime> findByMovieAndDateTimeAfterOrderByDateTimeAsc(Movie movie, LocalDateTime after);

    @Query("SELECT s FROM Showtime s WHERE s.movie.id = :movieId AND s.dateTime > CURRENT_TIMESTAMP ORDER BY s.dateTime")
    List<Showtime> findUpcomingByMovieId(Long movieId);
}