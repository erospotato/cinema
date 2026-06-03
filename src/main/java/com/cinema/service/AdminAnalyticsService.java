package com.cinema.service;

import com.cinema.model.Booking;
import com.cinema.model.Movie;
import com.cinema.model.Seat;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.MovieRepository;
import com.cinema.repository.SeatRepository;
import com.cinema.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminAnalyticsService {
    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final SeatRepository seatRepository;

    public AdminAnalyticsService(BookingRepository bookingRepository,
                                  ShowtimeRepository showtimeRepository,
                                  MovieRepository movieRepository,
                                  SeatRepository seatRepository) {
        this.bookingRepository = bookingRepository;
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.seatRepository = seatRepository;
    }

    public double getTotalRevenue() {
        return bookingRepository.findActive().stream()
                .mapToDouble(Booking::getTotalPrice)
                .sum();
    }

    public int getTotalConfirmedBookings() {
        return bookingRepository.findActive().size();
    }

    /** Occupancy rate per hall (0.0–1.0) */
    public Map<Long, Double> getOccupancyByHall() {
        Map<Long, Long> totalSeats = seatRepository.findAll().stream()
                .collect(Collectors.groupingBy(Seat::getHallId, Collectors.counting()));

        Map<Long, Long> bookedSeats = seatRepository.findAll().stream()
                .filter(s -> s.getStatus() == Seat.SeatStatus.BOOKED)
                .collect(Collectors.groupingBy(Seat::getHallId, Collectors.counting()));

        return totalSeats.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> bookedSeats.getOrDefault(e.getKey(), 0L) / (double) e.getValue()
                ));
    }

    /** Revenue per movie */
    public Map<Long, Double> getRevenueByMovie() {
        return bookingRepository.findActive().stream()
                .collect(Collectors.groupingBy(
                        b -> showtimeRepository.findById(b.getShowtimeId())
                                .map(s -> s.getMovieId()).orElse(-1L),
                        Collectors.summingDouble(Booking::getTotalPrice)
                ));
    }

    public void printReport() {
        System.out.println("\n========== ADMIN ANALYTICS REPORT ==========");
        System.out.printf("  Total Revenue      : $%.2f%n", getTotalRevenue());
        System.out.printf("  Confirmed Bookings : %d%n", getTotalConfirmedBookings());

        System.out.println("\n  Occupancy by Hall:");
        getOccupancyByHall().forEach((hallId, rate) ->
                System.out.printf("    Hall #%d : %.1f%%%n", hallId, rate * 100));

        System.out.println("\n  Revenue by Movie:");
        getRevenueByMovie().forEach((movieId, revenue) -> {
            String title = movieRepository.findById(movieId)
                    .map(Movie::getTitle).orElse("Unknown");
            System.out.printf("    %-25s : $%.2f%n", title, revenue);
        });
        System.out.println("=============================================\n");
    }
}
