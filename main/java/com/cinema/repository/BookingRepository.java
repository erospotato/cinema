package com.cinema.repository;

import com.cinema.model.Booking;
import com.cinema.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserOrderByBookedAtDesc(User user);
    List<Booking> findByShowtime_Id(Long showtimeId);

    @Query("SELECT COALESCE(SUM(b.totalPrice),0) FROM Booking b WHERE b.status = 'CONFIRMED'")
    double sumConfirmedRevenue();

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'CONFIRMED'")
    long countConfirmed();
}