package com.cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Booking {
    private int id;
    private int userId;
    private int showtimeId;
    private List<Integer> seatIds;
    private BookingStatus status;
    private double totalPrice;
    private LocalDateTime bookedAt;

    public enum BookingStatus { CONFIRMED, CANCELLED, PENDING }

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Booking(int id, int userId, int showtimeId, List<Integer> seatIds, double totalPrice) {
        this.id = id;
        this.userId = userId;
        this.showtimeId = showtimeId;
        this.seatIds = seatIds;
        this.totalPrice = totalPrice;
        this.status = BookingStatus.CONFIRMED;
        this.bookedAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getShowtimeId() { return showtimeId; }
    public List<Integer> getSeatIds() { return seatIds; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public double getTotalPrice() { return totalPrice; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public String getFormattedBookedAt() { return bookedAt.format(FORMATTER); }

    @Override
    public String toString() {
        return String.format("Booking{id=%d, userId=%d, showtimeId=%d, seats=%s, total=%.2f, status=%s, at='%s'}",
                id, userId, showtimeId, seatIds, totalPrice, status, getFormattedBookedAt());
    }
}
