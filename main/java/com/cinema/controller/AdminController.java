package com.cinema.controller;

import com.cinema.model.*;
import com.cinema.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.cinema.model.User;
import com.cinema.model.Hall;
import com.cinema.model.Movie;
import com.cinema.model.Showtime;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final UserService userService;
    private final com.cinema.repository.HallRepository hallRepository;

    public AdminController(MovieService movieService, ShowtimeService showtimeService,
                           SeatService seatService, BookingService bookingService,
                           UserService userService,
                           com.cinema.repository.HallRepository hallRepository) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
        this.seatService = seatService;
        this.bookingService = bookingService;
        this.userService = userService;
        this.hallRepository = hallRepository;
    }

    // ── Dashboard ──────────────────────────────────────────────────────────

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalRevenue",   bookingService.getTotalRevenue());
        model.addAttribute("totalBookings",  bookingService.getConfirmedCount());
        model.addAttribute("totalMovies",    movieService.findAll().size());
        model.addAttribute("totalUsers",     userService.getAllUsers().size());
        model.addAttribute("recentBookings", bookingService.findAll().stream().limit(10).toList());
        return "admin/dashboard";
    }

    // ── Movies ─────────────────────────────────────────────────────────────

    @GetMapping("/movies")
    public String listMovies(Model model) {
        model.addAttribute("movies", movieService.findAll());
        return "admin/movies";
    }

    @GetMapping("/movies/new")
    public String newMovieForm(Model model) {
        model.addAttribute("movie", new Movie());
        model.addAttribute("statuses", Movie.Status.values());
        return "admin/movie-form";
    }

    @GetMapping("/movies/{id}/edit")
    public String editMovieForm(@PathVariable Long id, Model model) {
        model.addAttribute("movie", movieService.findById(id).orElseThrow());
        model.addAttribute("statuses", Movie.Status.values());
        return "admin/movie-form";
    }

    @PostMapping("/movies/save")
    public String saveMovie(@RequestParam(required = false) Long id,
                            @RequestParam String title, @RequestParam String genre,
                            @RequestParam int durationMinutes, @RequestParam(required = false) String posterUrl,
                            @RequestParam(required = false) String description,
                            @RequestParam Movie.Status status, RedirectAttributes ra) {
        Movie movie = id != null ? movieService.findById(id).orElseThrow() : new Movie();
        movie.setTitle(title); movie.setGenre(genre);
        movie.setDurationMinutes(durationMinutes); movie.setPosterUrl(posterUrl);
        movie.setDescription(description); movie.setStatus(status);
        movieService.save(movie);
        ra.addFlashAttribute("successMsg", "Movie saved.");
        return "redirect:/admin/movies";
    }

    @PostMapping("/movies/{id}/delete")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes ra) {
        movieService.delete(id);
        ra.addFlashAttribute("successMsg", "Movie deleted.");
        return "redirect:/admin/movies";
    }

    // ── Halls ──────────────────────────────────────────────────────────────

    @GetMapping("/halls")
    public String listHalls(Model model) {
        model.addAttribute("halls", hallRepository.findAll());
        return "admin/halls";
    }

    @PostMapping("/halls/save")
    public String saveHall(@RequestParam(required = false) Long id,
                           @RequestParam String name,
                           @RequestParam int rows, @RequestParam int columns,
                           RedirectAttributes ra) {
        Hall hall;
        if (id != null) {
            hall = hallRepository.findById(id).orElseThrow();
            hall.setName(name); hall.setRows(rows); hall.setColumns(columns);
        } else {
            hall = hallRepository.save(new Hall(name, rows, columns));
            seatService.generateSeatsForHall(hall);
        }
        hallRepository.save(hall);
        ra.addFlashAttribute("successMsg", "Hall saved.");
        return "redirect:/admin/halls";
    }

    @PostMapping("/halls/{id}/delete")
    public String deleteHall(@PathVariable Long id, RedirectAttributes ra) {
        Hall hall = hallRepository.findById(id).orElseThrow();
        seatService.deleteByHall(hall);
        hallRepository.delete(hall);
        ra.addFlashAttribute("successMsg", "Hall deleted.");
        return "redirect:/admin/halls";
    }

    // ── Showtimes ──────────────────────────────────────────────────────────

    @GetMapping("/showtimes")
    public String listShowtimes(Model model) {
        model.addAttribute("showtimes", showtimeService.findAll());
        model.addAttribute("movies", movieService.findAll());
        model.addAttribute("halls", hallRepository.findAll());
        return "admin/showtimes";
    }

    @PostMapping("/showtimes/save")
    public String saveShowtime(@RequestParam Long movieId, @RequestParam Long hallId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTime,
                               @RequestParam double price, @RequestParam double vipPrice,
                               RedirectAttributes ra) {
        Showtime s = new Showtime();
        s.setMovie(movieService.findById(movieId).orElseThrow());
        s.setHall(hallRepository.findById(hallId).orElseThrow());
        s.setDateTime(dateTime); s.setPrice(price); s.setVipPrice(vipPrice);
        showtimeService.save(s);
        ra.addFlashAttribute("successMsg", "Showtime added.");
        return "redirect:/admin/showtimes";
    }

    @PostMapping("/showtimes/{id}/delete")
    public String deleteShowtime(@PathVariable Long id, RedirectAttributes ra) {
        showtimeService.delete(id);
        ra.addFlashAttribute("successMsg", "Showtime deleted.");
        return "redirect:/admin/showtimes";
    }

    // ── Bookings ───────────────────────────────────────────────────────────

    @GetMapping("/bookings")
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails ud,
                                RedirectAttributes ra) {
        User admin = userService.findByEmail(ud.getUsername()).orElseThrow();
        try {
            bookingService.cancel(id, admin);
            ra.addFlashAttribute("successMsg", "Booking cancelled.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    // ── Users ──────────────────────────────────────────────────────────────

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.deleteUser(id);
        ra.addFlashAttribute("successMsg", "User deleted.");
        return "redirect:/admin/users";
    }
}