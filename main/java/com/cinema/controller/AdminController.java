package com.cinema.controller;

import com.cinema.model.*;
import com.cinema.service.*;

import java.time.LocalDateTime;
import java.util.Scanner;

public class AdminController {
    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final UserService userService;
    private final AdminAnalyticsService analyticsService;
    private final AuthService authService;
    private final Scanner scanner;

    public AdminController(MovieService movieService, ShowtimeService showtimeService,
                           SeatService seatService, BookingService bookingService,
                           UserService userService, AdminAnalyticsService analyticsService,
                           AuthService authService, Scanner scanner) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
        this.seatService = seatService;
        this.bookingService = bookingService;
        this.userService = userService;
        this.analyticsService = analyticsService;
        this.authService = authService;
        this.scanner = scanner;
    }

    private void requireAdmin() {
        if (!authService.isAdmin())
            throw new SecurityException("Admin access required.");
    }

    // ── MOVIES ──────────────────────────────────────────────────────────────

    public void listMovies() {
        requireAdmin();
        System.out.println("\n========== ALL MOVIES ==========");
        movieService.getAllMovies().forEach(m ->
                System.out.printf("  [%d] %-30s | %-10s | %-15s | %s%n",
                        m.getId(), m.getTitle(), m.getGenre(), m.getFormattedDuration(), m.getStatus()));
        System.out.println("================================\n");
    }

    public void addMovie() {
        requireAdmin();
        System.out.println("\n--- ADD MOVIE ---");
        System.out.print("Title        : ");
        String title = scanner.nextLine().trim();
        System.out.print("Genre        : ");
        String genre = scanner.nextLine().trim();
        System.out.print("Duration (min): ");
        int dur = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Poster URL   : ");
        String poster = scanner.nextLine().trim();
        System.out.print("Status (NOW_SHOWING/COMING_SOON/ENDED): ");
        Movie.Status status = Movie.Status.valueOf(scanner.nextLine().trim().toUpperCase());
        Movie movie = movieService.addMovie(title, genre, dur, poster, status);
        System.out.println("✓ Movie added: " + movie);
    }

    public void editMovie() {
        requireAdmin();
        System.out.print("Movie ID to edit: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        Movie existing = movieService.getMovieById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found."));
        System.out.println("Editing: " + existing);
        System.out.print("New Title (blank=keep): ");
        String title = scanner.nextLine().trim();
        System.out.print("New Genre (blank=keep): ");
        String genre = scanner.nextLine().trim();
        System.out.print("New Duration min (0=keep): ");
        String durStr = scanner.nextLine().trim();
        System.out.print("New Poster URL (blank=keep): ");
        String poster = scanner.nextLine().trim();
        System.out.print("New Status (blank=keep): ");
        String statusStr = scanner.nextLine().trim();

        movieService.updateMovie(id,
                title.isEmpty() ? existing.getTitle() : title,
                genre.isEmpty() ? existing.getGenre() : genre,
                durStr.isEmpty() || durStr.equals("0") ? existing.getDurationMinutes() : Integer.parseInt(durStr),
                poster.isEmpty() ? existing.getPosterUrl() : poster,
                statusStr.isEmpty() ? existing.getStatus() : Movie.Status.valueOf(statusStr.toUpperCase()));
        System.out.println("✓ Movie updated.");
    }

    public void deleteMovie() {
        requireAdmin();
        System.out.print("Movie ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        movieService.removeMovie(id);
        System.out.println("✓ Movie deleted.");
    }

    // ── SHOWTIMES ───────────────────────────────────────────────────────────

    public void listShowtimes() {
        requireAdmin();
        System.out.println("\n========== ALL SHOWTIMES ==========");
        showtimeService.getAllShowtimes().forEach(s ->
                System.out.printf("  [%d] Movie#%d Hall#%d | %s | $%.2f std / $%.2f VIP%n",
                        s.getId(), s.getMovieId(), s.getHallId(),
                        s.getFormattedDateTime(), s.getPrice(), s.getVipPrice()));
        System.out.println("===================================\n");
    }

    public void addShowtime() {
        requireAdmin();
        System.out.println("\n--- ADD SHOWTIME ---");
        System.out.print("Movie ID  : ");
        int movieId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Hall ID   : ");
        int hallId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("DateTime (yyyy-MM-ddTHH:mm): ");
        LocalDateTime dt = LocalDateTime.parse(scanner.nextLine().trim());
        System.out.print("Std Price : ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("VIP Price : ");
        double vipPrice = Double.parseDouble(scanner.nextLine().trim());
        Showtime st = showtimeService.addShowtime(movieId, hallId, dt, price, vipPrice);
        System.out.println("✓ Showtime added: " + st);
    }

    public void deleteShowtime() {
        requireAdmin();
        System.out.print("Showtime ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        showtimeService.removeShowtime(id);
        System.out.println("✓ Showtime deleted.");
    }

    // ── BOOKINGS ─────────────────────────────────────────────────────────────

    public void listAllBookings() {
        requireAdmin();
        System.out.println("\n========== ALL BOOKINGS ==========");
        bookingService.getAllBookings().forEach(b ->
                System.out.printf("  [%d] User#%d Show#%d | Seats:%s | $%.2f | %s | %s%n",
                        b.getId(), b.getUserId(), b.getShowtimeId(),
                        b.getSeatIds(), b.getTotalPrice(), b.getStatus(), b.getFormattedBookedAt()));
        System.out.println("===================================\n");
    }

    // ── USERS ────────────────────────────────────────────────────────────────

    public void listUsers() {
        requireAdmin();
        System.out.println("\n========== ALL USERS ==========");
        userService.getAllUsers().forEach(u ->
                System.out.printf("  [%d] %-20s | %-30s | %-5s | %d pts%n",
                        u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getLoyaltyPoints()));
        System.out.println("================================\n");
    }

    public void deleteUser() {
        requireAdmin();
        System.out.print("User ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        userService.deleteUser(id);
        System.out.println("✓ User deleted.");
    }

    // ── ANALYTICS ────────────────────────────────────────────────────────────

    public void showDashboard() {
        requireAdmin();
        analyticsService.printReport();
    }
}
