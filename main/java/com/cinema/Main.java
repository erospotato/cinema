package com.cinema;

import com.cinema.controller.AdminController;
import com.cinema.controller.AuthController;
import com.cinema.controller.UserController;
import com.cinema.model.*;
import com.cinema.repository.*;
import com.cinema.service.*;

import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // ── Wire up repositories ──────────────────────────────────────
        UserRepository     userRepo     = new UserRepository();
        MovieRepository    movieRepo    = new MovieRepository();
        HallRepository     hallRepo     = new HallRepository();
        ShowtimeRepository showtimeRepo = new ShowtimeRepository();
        SeatRepository     seatRepo     = new SeatRepository();
        BookingRepository  bookingRepo  = new BookingRepository();

        // ── Wire up services ─────────────────────────────────────────
        UserService      userService      = new UserService(userRepo);
        AuthService      authService      = new AuthService(userRepo);
        MovieService     movieService     = new MovieService(movieRepo);
        SeatService      seatService      = new SeatService(seatRepo);
        ShowtimeService  showtimeService  = new ShowtimeService(showtimeRepo);
        BookingService   bookingService   = new BookingService(bookingRepo, seatRepo, showtimeRepo, userService);
        AdminAnalyticsService analyticsService =
                new AdminAnalyticsService(bookingRepo, showtimeRepo, movieRepo, seatRepo);

        // ── Seed demo data ────────────────────────────────────────────
        seedData(authService, movieService, hallRepo, seatService, showtimeService);

        // ── Wire up controllers ───────────────────────────────────────
        Scanner scanner = new Scanner(System.in);
        AuthController  authCtrl  = new AuthController(authService, scanner);
        UserController  userCtrl  = new UserController(movieService, showtimeService, seatService,
                bookingService, userService, authService, scanner);
        AdminController adminCtrl = new AdminController(movieService, showtimeService, seatService,
                bookingService, userService, analyticsService, authService, scanner);

        // ── Launch app ────────────────────────────────────────────────
        printBanner();
        runMainLoop(scanner, authCtrl, userCtrl, adminCtrl, authService);
        scanner.close();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MAIN LOOP
    // ─────────────────────────────────────────────────────────────────────────

    private static void runMainLoop(Scanner scanner, AuthController authCtrl,
                                    UserController userCtrl, AdminController adminCtrl,
                                    AuthService authService) {
        boolean running = true;
        while (running) {
            if (!authService.isLoggedIn()) {
                printGuestMenu();
                System.out.print("Choose: ");
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1": authCtrl.handleLogin();    break;
                    case "2": authCtrl.handleRegister(); break;
                    case "0": running = false;           break;
                    default:  System.out.println("Invalid option.");
                }
            } else if (authService.isAdmin()) {
                printAdminMenu();
                System.out.print("Choose: ");
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1":  adminCtrl.showDashboard();    break;
                        case "2":  adminCtrl.listMovies();       break;
                        case "3":  adminCtrl.addMovie();         break;
                        case "4":  adminCtrl.editMovie();        break;
                        case "5":  adminCtrl.deleteMovie();      break;
                        case "6":  adminCtrl.listShowtimes();    break;
                        case "7":  adminCtrl.addShowtime();      break;
                        case "8":  adminCtrl.deleteShowtime();   break;
                        case "9":  adminCtrl.listAllBookings();  break;
                        case "10": adminCtrl.listUsers();        break;
                        case "11": adminCtrl.deleteUser();       break;
                        case "0":  authCtrl.handleLogout();      break;
                        default:   System.out.println("Invalid option.");
                    }
                } catch (Exception e) {
                    System.out.println("✗ Error: " + e.getMessage());
                }
            } else {
                printUserMenu();
                System.out.print("Choose: ");
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1": userCtrl.showMovies();         break;
                        case "2": userCtrl.showMovieDetail();    break;
                        case "3": userCtrl.handleBook();         break;
                        case "4": userCtrl.showMyBookings();     break;
                        case "5": userCtrl.handleCancelBooking();break;
                        case "6": userCtrl.showProfile();        break;
                        case "0": authCtrl.handleLogout();       break;
                        default:  System.out.println("Invalid option.");
                    }
                } catch (Exception e) {
                    System.out.println("✗ Error: " + e.getMessage());
                }
            }
        }
        System.out.println("Goodbye! 🎬");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MENUS
    // ─────────────────────────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println("""
                 ██████╗██╗███╗   ██╗███████╗███╗   ███╗ █████╗
                ██╔════╝██║████╗  ██║██╔════╝████╗ ████║██╔══██╗
                ██║     ██║██╔██╗ ██║█████╗  ██╔████╔██║███████║
                ██║     ██║██║╚██╗██║██╔══╝  ██║╚██╔╝██║██╔══██║
                ╚██████╗██║██║ ╚████║███████╗██║ ╚═╝ ██║██║  ██║
                 ╚═════╝╚═╝╚═╝  ╚═══╝╚══════╝╚═╝     ╚═╝╚═╝  ╚═╝
                    🎬  Cinema Booking System  🎬
                """);
    }

    private static void printGuestMenu() {
        System.out.println("""
                \n====== WELCOME ======
                  1. Login
                  2. Register
                  0. Exit
                =====================""");
    }

    private static void printUserMenu() {
        System.out.println("""
                \n====== USER MENU ======
                  1. View Now Showing
                  2. Movie Detail & Showtimes
                  3. Book Seats
                  4. My Bookings
                  5. Cancel Booking
                  6. My Profile
                  0. Logout
                ========================""");
    }

    private static void printAdminMenu() {
        System.out.println("""
                \n====== ADMIN MENU ======
                  --- Analytics ---
                  1.  Dashboard / Report
                  --- Movies ---
                  2.  List Movies
                  3.  Add Movie
                  4.  Edit Movie
                  5.  Delete Movie
                  --- Showtimes ---
                  6.  List Showtimes
                  7.  Add Showtime
                  8.  Delete Showtime
                  --- Bookings & Users ---
                  9.  All Bookings
                  10. All Users
                  11. Delete User
                  0.  Logout
                ========================""");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  SEED
    // ─────────────────────────────────────────────────────────────────────────

    private static void seedData(AuthService authService, MovieService movieService,
                                  HallRepository hallRepo, SeatService seatService,
                                  ShowtimeService showtimeService) {
        // Admin user
        User admin = authService.register("Admin", "admin@cinema.com", "admin123");
        admin.setRole(User.Role.ADMIN);

        // Regular users
        authService.register("Alice", "alice@mail.com", "pass123");
        authService.register("Bob",   "bob@mail.com",   "pass456");

        // Movies
        Movie m1 = movieService.addMovie("Avengers: Endgame", "Action",    181, "/posters/avengers.jpg", Movie.Status.NOW_SHOWING);
        Movie m2 = movieService.addMovie("Interstellar",       "Sci-Fi",    169, "/posters/inter.jpg",    Movie.Status.NOW_SHOWING);
        Movie m3 = movieService.addMovie("Dune: Part Two",     "Sci-Fi",    166, "/posters/dune2.jpg",    Movie.Status.COMING_SOON);

        // Halls
        com.cinema.model.Hall hall1 = hallRepo.save(new com.cinema.model.Hall(0, "Hall A", 5, 8));
        com.cinema.model.Hall hall2 = hallRepo.save(new com.cinema.model.Hall(0, "Hall B", 4, 6));

        // Generate seats
        seatService.generateSeatsForHall(hall1);
        seatService.generateSeatsForHall(hall2);

        // Showtimes
        showtimeService.addShowtime(m1.getId(), hall1.getId(), LocalDateTime.now().plusDays(1).withHour(14).withMinute(0), 8.50, 12.00);
        showtimeService.addShowtime(m1.getId(), hall1.getId(), LocalDateTime.now().plusDays(1).withHour(18).withMinute(30), 8.50, 12.00);
        showtimeService.addShowtime(m2.getId(), hall2.getId(), LocalDateTime.now().plusDays(2).withHour(16).withMinute(0), 9.00, 13.50);

        System.out.println("✓ Demo data seeded. Admin: admin@cinema.com / admin123");
    }
}
