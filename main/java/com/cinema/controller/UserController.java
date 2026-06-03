package com.cinema.controller;

import com.cinema.model.*;
import com.cinema.service.*;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class UserController {
    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final UserService userService;
    private final AuthService authService;
    private final Scanner scanner;

    public UserController(MovieService movieService, ShowtimeService showtimeService,
                          SeatService seatService, BookingService bookingService,
                          UserService userService, AuthService authService, Scanner scanner) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
        this.seatService = seatService;
        this.bookingService = bookingService;
        this.userService = userService;
        this.authService = authService;
        this.scanner = scanner;
    }

    public void showMovies() {
        System.out.println("\n========== NOW SHOWING ==========");
        List<Movie> movies = movieService.getNowShowing();
        if (movies.isEmpty()) {
            System.out.println("  No movies currently showing.");
            return;
        }
        movies.forEach(m -> System.out.printf("  [%d] %-30s | %-15s | %s%n",
                m.getId(), m.getTitle(), m.getGenre(), m.getFormattedDuration()));
        System.out.println("=================================\n");
    }

    public void showMovieDetail() {
        System.out.print("Enter Movie ID: ");
        int movieId = Integer.parseInt(scanner.nextLine().trim());
        Movie movie = movieService.getMovieById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found."));

        System.out.println("\n--- " + movie.getTitle() + " ---");
        System.out.println("  Genre    : " + movie.getGenre());
        System.out.println("  Duration : " + movie.getFormattedDuration());
        System.out.println("  Status   : " + movie.getStatus());
        System.out.println("\n  Showtimes:");
        List<Showtime> showtimes = showtimeService.getShowtimesForMovie(movieId);
        if (showtimes.isEmpty()) {
            System.out.println("    No showtimes available.");
        } else {
            showtimes.forEach(s -> System.out.printf("    [%d] %s | $%.2f std | $%.2f VIP%n",
                    s.getId(), s.getFormattedDateTime(), s.getPrice(), s.getVipPrice()));
        }
    }

    public void handleBook() {
        User user = authService.getCurrentUser()
                .orElseThrow(() -> new SecurityException("Please login first."));

        System.out.print("Showtime ID: ");
        int showtimeId = Integer.parseInt(scanner.nextLine().trim());

        Showtime showtime = showtimeService.getShowtimeById(showtimeId)
                .orElseThrow(() -> new IllegalArgumentException("Showtime not found."));

        seatService.printSeatMap(showtime.getHallId());

        System.out.println("Enter seat codes separated by commas (e.g. A-1,A-2): ");
        String input = scanner.nextLine().trim();
        String[] codes = input.split(",");

        List<Integer> seatIds = Arrays.stream(codes)
                .map(code -> seatService.getSeatByCode(showtime.getHallId(), code.trim()).getId())
                .collect(Collectors.toList());

        try {
            Booking booking = bookingService.bookSeats(user.getId(), showtimeId, seatIds);
            System.out.println("\n✓ Booking Confirmed!");
            System.out.println("  Booking ID : " + booking.getId());
            System.out.printf("  Total Price: $%.2f%n", booking.getTotalPrice());
            System.out.println("  Booked At  : " + booking.getFormattedBookedAt());
            System.out.println("  You earned " + (10 * seatIds.size()) + " loyalty points!");
        } catch (Exception e) {
            System.out.println("✗ Booking failed: " + e.getMessage());
        }
    }

    public void showMyBookings() {
        User user = authService.getCurrentUser()
                .orElseThrow(() -> new SecurityException("Please login first."));

        System.out.println("\n========== MY BOOKINGS ==========");
        List<Booking> bookings = bookingService.getBookingsByUser(user.getId());
        if (bookings.isEmpty()) {
            System.out.println("  No bookings yet.");
            return;
        }
        bookings.forEach(b -> System.out.printf("  [%d] Showtime #%d | Seats: %s | $%.2f | %s | %s%n",
                b.getId(), b.getShowtimeId(), b.getSeatIds(), b.getTotalPrice(),
                b.getStatus(), b.getFormattedBookedAt()));
        System.out.println("=================================\n");
    }

    public void handleCancelBooking() {
        User user = authService.getCurrentUser()
                .orElseThrow(() -> new SecurityException("Please login first."));

        System.out.print("Booking ID to cancel: ");
        int bookingId = Integer.parseInt(scanner.nextLine().trim());

        try {
            bookingService.cancelBooking(bookingId, user.getId());
            System.out.println("✓ Booking #" + bookingId + " cancelled.");
        } catch (Exception e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    public void showProfile() {
        User user = authService.getCurrentUser()
                .orElseThrow(() -> new SecurityException("Please login first."));

        System.out.println("\n========== PROFILE ==========");
        System.out.println("  Name           : " + user.getName());
        System.out.println("  Email          : " + user.getEmail());
        System.out.println("  Role           : " + user.getRole());
        System.out.println("  Loyalty Points : " + user.getLoyaltyPoints());
        System.out.println("==============================\n");
    }
}
