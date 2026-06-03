package com.cinema.service;

import com.cinema.model.*;
import com.cinema.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatService seatService;
    private final UserService userService;

    @Value("${app.loyalty.points-per-seat:10}")
    private int pointsPerSeat;

    public BookingService(BookingRepository bookingRepository,
                          SeatService seatService,
                          UserService userService) {
        this.bookingRepository = bookingRepository;
        this.seatService = seatService;
        this.userService = userService;
    }

    public Booking book(User user, Showtime showtime, List<Long> seatIds) {
        List<Seat> seats = seatIds.stream()
                .map(seatService::findById)
                .toList();

        // Validate availability
        seats.forEach(seat -> {
            if (!seat.isAvailable())
                throw new IllegalStateException("Seat " + seat.getCode() + " is no longer available.");
        });

        // Calculate total
        double total = seats.stream().mapToDouble(s ->
                s.getType() == Seat.SeatType.VIP ? showtime.getVipPrice() : showtime.getPrice()
        ).sum();

        // Mark seats booked
        seats.forEach(seatService::bookSeat);

        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShowtime(showtime);
        booking.setSeats(seats);
        booking.setTotalPrice(total);
        Booking saved = bookingRepository.save(booking);

        // Award loyalty points
        userService.addPoints(user.getId(), pointsPerSeat * seats.size());

        return saved;
    }

    public void cancel(Long bookingId, User requestingUser) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."));

        boolean isOwner = booking.getUser().getId().equals(requestingUser.getId());
        boolean isAdmin = requestingUser.getRole() == User.Role.ADMIN;
        if (!isOwner && !isAdmin)
            throw new SecurityException("Not authorized to cancel this booking.");

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED)
            throw new IllegalStateException("Booking is already cancelled.");

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.getSeats().forEach(seatService::releaseSeat);
        bookingRepository.save(booking);

        if (isOwner)
            userService.deductPoints(requestingUser.getId(), pointsPerSeat * booking.getSeats().size());
    }

    public List<Booking> findByUser(User user) {
        return bookingRepository.findByUserOrderByBookedAtDesc(user);
    }

    public List<Booking> findAll() { return bookingRepository.findAll(); }

    public double getTotalRevenue() { return bookingRepository.sumConfirmedRevenue(); }

    public long getConfirmedCount() { return bookingRepository.countConfirmed(); }
}