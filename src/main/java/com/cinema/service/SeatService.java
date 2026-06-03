package com.cinema.service;

import com.cinema.model.Hall;
import com.cinema.model.Seat;
import com.cinema.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<Seat> generateSeatsForHall(Hall hall) {
        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < hall.getRows(); r++) {
            char rowLabel = (char) ('A' + r);
            // Last row is VIP
            Seat.SeatType type = (r == hall.getRows() - 1) ? Seat.SeatType.VIP : Seat.SeatType.STANDARD;
            for (int c = 1; c <= hall.getColumns(); c++) {
                seats.add(seatRepository.save(new Seat(hall, rowLabel, c, type)));
            }
        }
        return seats;
    }

    public List<Seat> getSeatsByHall(Hall hall) {
        return seatRepository.findByHallOrderByRowLabelAscNumberAsc(hall);
    }

    public List<Seat> getAvailableSeats(Hall hall) {
        return seatRepository.findByHallAndStatus(hall, Seat.SeatStatus.AVAILABLE);
    }

    public Seat findById(Long id) {
        return seatRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Seat not found: " + id));
    }

    public void bookSeat(Seat seat) {
        seat.setStatus(Seat.SeatStatus.BOOKED);
        seatRepository.save(seat);
    }

    public void releaseSeat(Seat seat) {
        seat.setStatus(Seat.SeatStatus.AVAILABLE);
        seatRepository.save(seat);
    }

    public void deleteByHall(Hall hall) {
        seatRepository.deleteAll(seatRepository.findByHall(hall));
    }
}
