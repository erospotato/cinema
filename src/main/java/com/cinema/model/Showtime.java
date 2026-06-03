package com.cinema.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class Showtime {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Movie movie;

    @ManyToOne(optional = false)
    private Hall hall;

    private LocalDateTime dateTime;
    private double price;
    private double vipPrice;

    public Showtime() {}

    public Showtime(Movie movie, Hall hall, LocalDateTime dateTime, double price, double vipPrice) {
        this.movie = movie;
        this.hall = hall;
        this.dateTime = dateTime;
        this.price = price;
        this.vipPrice = vipPrice;
    }

    public Long getId() { return id; }

    public Movie getMovie() { return movie; }
    public void setMovie(Movie movie) { this.movie = movie; }

    public Long getMovieId() {
        return movie != null ? movie.getId() : null;
    }

    public Hall getHall() { return hall; }
    public void setHall(Hall hall) { this.hall = hall; }

    public Long getHallId() {
        return hall != null ? hall.getId() : null;
    }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getVipPrice() { return vipPrice; }
    public void setVipPrice(double vipPrice) { this.vipPrice = vipPrice; }

    public String getFormattedDateTime() {
        return dateTime != null ? dateTime.format(FORMATTER) : "";
    }

    @Override
    public String toString() {
        return String.format("Showtime{id=%d, movie=%s, hall=%s, dateTime='%s', price=%.2f}",
                id,
                movie != null ? movie.getTitle() : "Unknown",
                hall != null ? hall.getName() : "Unknown",
                getFormattedDateTime(),
                price);
    }
}
