package com.cinema.service;

import com.cinema.model.Hall;
import com.cinema.model.Seat;
import com.cinema.repository.SeatRepository;

import java.util.ArrayList;
import java.util.List;

public class SeatService {
    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    /**
     * Generates the seat grid for a hall.
     * Last row is VIP by default.
     */
    public List<Seat> generateSeatsForHall(Hall hall) {
        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < hall.getRows(); r++) {
            char rowLabel = (char) ('A' + r);
            Seat.SeatType type = (r == hall.getRows() - 1) ? Seat.SeatType.VIP : Seat.SeatType.STANDARD;
            for (int c = 1; c <= hall.getColumns(); c++) {
                Seat seat = new Seat(0, hall.getId(), rowLabel, c, type);
                seats.add(seatRepository.save(seat));
            }
        }
        return seats;
    }

    public List<Seat> getSeatsByHall(int hallId) {
        return seatRepository.findByHallId(hallId);
    }

    public List<Seat> getAvailableSeats(int hallId) {
        return seatRepository.findAvailableByHallId(hallId);
    }

    public Seat getSeatByCode(int hallId, String code) {
        return seatRepository.findByHallAndCode(hallId, code)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found: " + code));
    }

    public void lockSeat(int seatId) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found: " + seatId));
        if (!seat.isAvailable()) throw new IllegalStateException("Seat " + seat.getCode() + " is not available.");
        seat.setStatus(Seat.SeatStatus.LOCKED);
        seatRepository.save(seat);
    }

    public void bookSeat(int seatId) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found: " + seatId));
        seat.setStatus(Seat.SeatStatus.BOOKED);
        seatRepository.save(seat);
    }

    public void releaseSeat(int seatId) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found: " + seatId));
        seat.setStatus(Seat.SeatStatus.AVAILABLE);
        seatRepository.save(seat);
    }

    /**
     * Prints a visual seat map to the console.
     */
    public void printSeatMap(int hallId) {
        List<Seat> seats = getSeatsByHall(hallId);
        if (seats.isEmpty()) { System.out.println("No seats found for hall " + hallId); return; }

        System.out.println("\n         🎬  SCREEN  🎬");
        System.out.println("  " + "=".repeat(seats.stream().mapToInt(Seat::getNumber).max().orElse(1) * 7));

        char currentRow = 0;
        for (Seat seat : seats) {
            if (seat.getRowLabel() != currentRow) {
                if (currentRow != 0) System.out.println();
                currentRow = seat.getRowLabel();
                System.out.printf("  %c  ", currentRow);
            }
            String display;
            switch (seat.getStatus()) {
                case AVAILABLE: display = seat.getType() == Seat.SeatType.VIP ? "[VIP]" : "[ AV]"; break;
                case BOOKED:    display = "[ BO]"; break;
                case LOCKED:    display = "[ LK]"; break;
                default:        display = "[???]"; break;
            }
            System.out.print(display + " ");
        }
        System.out.println("\n");
        System.out.println("  Legend:  [ AV] Available   [VIP] VIP Available   [ BO] Booked   [ LK] Locked");
    }
}
