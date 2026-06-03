package com.cinema.controller;

import com.cinema.model.*;
import com.cinema.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class UserController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final UserService userService;

    public UserController(MovieService movieService, ShowtimeService showtimeService,
                          SeatService seatService, BookingService bookingService,
                          UserService userService) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
        this.seatService = seatService;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    // ── Helper ─────────────────────────────────────────────────────────────
    private User resolveUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername()).orElseThrow();
    }

    // ── Movies ─────────────────────────────────────────────────────────────

    @GetMapping({"/", "/movies"})
    public String movies(Model model) {
        model.addAttribute("nowShowing",  movieService.findNowShowing());
        model.addAttribute("comingSoon",  movieService.findComingSoon());
        return "user/home";
    }

    @GetMapping("/movies/{id}")
    public String movieDetail(@PathVariable Long id, Model model) {
        Movie movie = movieService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        model.addAttribute("movie", movie);
        model.addAttribute("showtimes", showtimeService.findUpcomingByMovieId(id));
        return "user/movie-detail";
    }

    // ── Seat Selection ─────────────────────────────────────────────────────

    @GetMapping("/book/{showtimeId}")
    public String seatSelection(@PathVariable Long showtimeId, Model model) {
        Showtime showtime = showtimeService.findById(showtimeId)
                .orElseThrow(() -> new IllegalArgumentException("Showtime not found"));
        List<Seat> seats = seatService.getSeatsByHall(showtime.getHall());
        model.addAttribute("showtime", showtime);
        model.addAttribute("seats", seats);
        return "user/seat-selection";
    }

    @PostMapping("/book/confirm")
    public String confirmBooking(@RequestParam Long showtimeId,
                                 @RequestParam List<Long> seatIds,
                                 @AuthenticationPrincipal UserDetails ud,
                                 RedirectAttributes ra) {
        User user = resolveUser(ud);
        Showtime showtime = showtimeService.findById(showtimeId).orElseThrow();
        try {
            Booking booking = bookingService.book(user, showtime, seatIds);
            ra.addFlashAttribute("booking", booking);
            return "redirect:/my-bookings?success=" + booking.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/book/" + showtimeId;
        }
    }

    // ── My Bookings ────────────────────────────────────────────────────────

    @GetMapping("/my-bookings")
    public String myBookings(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = resolveUser(ud);
        model.addAttribute("bookings", bookingService.findByUser(user));
        return "user/my-bookings";
    }

    @PostMapping("/my-bookings/cancel/{bookingId}")
    public String cancelBooking(@PathVariable Long bookingId,
                                @AuthenticationPrincipal UserDetails ud,
                                RedirectAttributes ra) {
        User user = resolveUser(ud);
        try {
            bookingService.cancel(bookingId, user);
            ra.addFlashAttribute("successMsg", "Booking cancelled successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/my-bookings";
    }

    // ── Profile ────────────────────────────────────────────────────────────

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("user", resolveUser(ud));
        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails ud,
                                @RequestParam String name,
                                @RequestParam String email,
                                RedirectAttributes ra) {
        User user = resolveUser(ud);
        try {
            userService.updateProfile(user.getId(), name, email);
            ra.addFlashAttribute("successMsg", "Profile updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/profile";
    }
}