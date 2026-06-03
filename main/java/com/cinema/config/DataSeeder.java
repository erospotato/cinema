package com.cinema.config;

import com.cinema.model.*;
import com.cinema.repository.*;
import com.cinema.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDatabase(UserRepository userRepo,
                                   MovieRepository movieRepo,
                                   HallRepository hallRepo,
                                   SeatService seatService,
                                   ShowtimeRepository showtimeRepo,
                                   PasswordEncoder encoder) {
        return args -> {
            // Only seed if empty
            if (userRepo.count() > 0) return;

            // ── Users ─────────────────────────────────────────────────
            User admin = new User("Admin", "admin@cinema.com", encoder.encode("admin123"), User.Role.ADMIN);
            User alice = new User("Alice",  "alice@mail.com",  encoder.encode("pass123"),  User.Role.USER);
            User bob   = new User("Bob",    "bob@mail.com",    encoder.encode("pass456"),  User.Role.USER);
            userRepo.save(admin); userRepo.save(alice); userRepo.save(bob);

            // ── Movies ────────────────────────────────────────────────
            Movie m1 = new Movie(); m1.setTitle("Avengers: Endgame"); m1.setGenre("Action");
            m1.setDurationMinutes(181); m1.setStatus(Movie.Status.NOW_SHOWING);
            m1.setDescription("The Avengers assemble one final time to undo the damage caused by Thanos.");
            m1.setPosterUrl("https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg");

            Movie m2 = new Movie(); m2.setTitle("Interstellar"); m2.setGenre("Sci-Fi");
            m2.setDurationMinutes(169); m2.setStatus(Movie.Status.NOW_SHOWING);
            m2.setDescription("A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.");
            m2.setPosterUrl("https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg");

            Movie m3 = new Movie(); m3.setTitle("Dune: Part Two"); m3.setGenre("Sci-Fi");
            m3.setDurationMinutes(166); m3.setStatus(Movie.Status.COMING_SOON);
            m3.setDescription("Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators.");
            m3.setPosterUrl("https://image.tmdb.org/t/p/w500/czembW0Rk1Ke7lCJGahbOhdCuhV.jpg");

            movieRepo.save(m1); movieRepo.save(m2); movieRepo.save(m3);

            // ── Halls & Seats ─────────────────────────────────────────
            Hall h1 = hallRepo.save(new Hall("Hall A", 6, 8));
            Hall h2 = hallRepo.save(new Hall("Hall B", 5, 6));
            seatService.generateSeatsForHall(h1);
            seatService.generateSeatsForHall(h2);

            // ── Showtimes ─────────────────────────────────────────────
            LocalDateTime base = LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0);

            Showtime s1 = new Showtime(); s1.setMovie(m1); s1.setHall(h1);
            s1.setDateTime(base.withHour(14)); s1.setPrice(8.50); s1.setVipPrice(12.00);

            Showtime s2 = new Showtime(); s2.setMovie(m1); s2.setHall(h1);
            s2.setDateTime(base.withHour(19)); s2.setPrice(8.50); s2.setVipPrice(12.00);

            Showtime s3 = new Showtime(); s3.setMovie(m2); s3.setHall(h2);
            s3.setDateTime(base.plusDays(1).withHour(16)); s3.setPrice(9.00); s3.setVipPrice(13.50);

            showtimeRepo.save(s1); showtimeRepo.save(s2); showtimeRepo.save(s3);

            System.out.println("✓ Demo data seeded. Login: admin@cinema.com / admin123");
        };
    }
}