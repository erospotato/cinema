package com.cinema.repository;

import com.cinema.model.Hall;
import com.cinema.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByHall(Hall hall);
    List<Seat> findByHallAndStatus(Hall hall, Seat.SeatStatus status);
    List<Seat> findByHallOrderByRowLabelAscNumberAsc(Hall hall);
}
