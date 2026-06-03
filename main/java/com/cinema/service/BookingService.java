package com.cinema.service;

import com.cinema.model.Booking;
import com.cinema.model.Seat;
import com.cinema.model.Showtime;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.SeatRepository;
import com.cinema.repository.ShowtimeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingService {
    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;
    private final UserService userService;

    private static final int POINTS_PER_BOOKING = 10;

    public BookingService(BookingRepository bookingRepository,
                          SeatRepository seatRepository,
                          ShowtimeRepository showtimeRepository,
                          UserService userService) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.showtimeRepository = showtimeRepository;
        this.userService = userService;
    }

    /**
     * Books seats for a given user and showtime.
     * @param userId     the user making the booking
     * @param showtimeId the target showtime
     * @param seatIds    list of seat IDs to book
     * @return the confirmed Booking
     */
    public Booking bookSeats(int userId, int showtimeId, List<Integer> seatIds) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new IllegalArgumentException("Showtime not found: " + showtimeId));

        // Validate & lock seats
        List<Seat> seatsToBook = new ArrayList<>();
        for (int seatId : seatIds) {
            Seat seat = seatRepository.findById(seatId)
                    .orElseThrow(() -> new IllegalArgumentException("Seat not found: " + seatId));
            if (!seat.isAvailable()) {
                throw new IllegalStateException("Seat " + seat.getCode() + " is not available.");
            }
            seatsToBook.add(seat);
        }

        // Calculate total
        double total = seatsToBook.stream().mapToDouble(s ->
                s.getType() == Seat.SeatType.VIP ? showtime.getVipPrice() : showtime.getPrice()
        ).sum();

        // Mark seats as booked
        for (Seat seat : seatsToBook) {
            seat.setStatus(Seat.SeatStatus.BOOKED);
            seatRepository.save(seat);
        }

        // Save booking
        Booking booking = new Booking(0, userId, showtimeId, new ArrayList<>(seatIds), total);
        Booking saved = bookingRepository.save(booking);

        // Award loyalty points
        userService.addPoints(userId, POINTS_PER_BOOKING * seatIds.size());

        return saved;
    }

    /**
     * Cancels a booking and releases seats.
     */
    public void cancelBooking(int bookingId, int requestingUserId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled.");
        }

        // Only owner or admin can cancel
        boolean isOwner = booking.getUserId() == requestingUserId;
        if (!isOwner) {
            throw new SecurityException("You are not allowed to cancel this booking.");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Release seats
        for (int seatId : booking.getSeatIds()) {
            seatRepository.findById(seatId).ifPresent(seat -> {
                seat.setStatus(Seat.SeatStatus.AVAILABLE);
                seatRepository.save(seat);
            });
        }

        // Deduct loyalty points
        userService.deductPoints(requestingUserId, POINTS_PER_BOOKING * booking.getSeatIds().size());
    }

    public Optional<Booking> getBookingById(int id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByUser(int userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public boolean isSeatAvailable(int seatId) {
        return seatRepository.findById(seatId)
                .map(Seat::isAvailable)
                .orElse(false);
    }
}
