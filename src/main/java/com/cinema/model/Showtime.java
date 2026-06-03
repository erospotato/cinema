package com.cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Showtime {
    private int id;
    private int movieId;
    private int hallId;
    private LocalDateTime dateTime;
    private double price;
    private double vipPrice;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Showtime(int id, int movieId, int hallId, LocalDateTime dateTime, double price, double vipPrice) {
        this.id = id;
        this.movieId = movieId;
        this.hallId = hallId;
        this.dateTime = dateTime;
        this.price = price;
        this.vipPrice = vipPrice;
    }

    public Showtime() {
        //TODO Auto-generated constructor stub
    }

    public int getId() { return id; }
    public int getMovieId() { return movieId; }
    public int getHallId() { return hallId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getVipPrice() { return vipPrice; }
    public void setVipPrice(double vipPrice) { this.vipPrice = vipPrice; }

    public String getFormattedDateTime() { return dateTime.format(FORMATTER); }

    @Override
    public String toString() {
        return String.format("Showtime{id=%d, movieId=%d, hallId=%d, dateTime='%s', price=%.2f}",
                id, movieId, hallId, getFormattedDateTime(), price);
    }

    public void setMovie(Movie orElseThrow) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setMovie'");
    }

    public void setHall(Hall orElseThrow) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setHall'");
    }

    public int getHall() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getHall'");
    }
}
