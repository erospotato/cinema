package com.cinema.repository;

import com.cinema.model.Booking;
import com.cinema.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStatus(Booking.BookingStatus status);
    List<Booking> findByUserOrderByBookedAtDesc(User user);

    default List<Booking> findActive() {
        return findByStatus(Booking.BookingStatus.CONFIRMED);
    }

    default double sumConfirmedRevenue() {
        return findActive().stream()
                .mapToDouble(Booking::getTotalPrice)
                .sum();
    }

    default long countConfirmed() {
        return findActive().size();
    }
}
