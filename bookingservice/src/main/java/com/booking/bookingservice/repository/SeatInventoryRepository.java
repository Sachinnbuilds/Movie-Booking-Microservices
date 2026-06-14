package com.booking.bookingservice.repository;

import com.booking.bookingservice.entity.SeatInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SeatInventoryRepository extends JpaRepository<SeatInventory, Long> {
    Optional<SeatInventory> findByShowIdAndSeatNumber(Long showId, String seatNumber);
}
