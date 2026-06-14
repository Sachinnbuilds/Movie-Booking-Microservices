package com.booking.bookingservice.service;
import com.booking.bookingservice.entity.SeatInventory;
import com.booking.bookingservice.entity.SeatStatus;
import com.booking.bookingservice.repository.SeatInventoryRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class SeatCleanupScheduler {
    private final SeatInventoryRepository seatInventoryRepository;

    public SeatCleanupScheduler(SeatInventoryRepository seatInventoryRepository) {
        this.seatInventoryRepository = seatInventoryRepository;
    }

    // This background task runs automatically every 10 seconds (10000 milliseconds)
    @Scheduled(fixedRate = 10000)
    @Transactional
    public void releaseExpiredLocks() {
        LocalDateTime now = LocalDateTime.now();

        // Custom query logic executed right out of JPA by finding all expired locks
        // In production, you'd write a custom query method in your repository, but we can do a quick check here.
        List<SeatInventory> allSeats = seatInventoryRepository.findAll();

        for (SeatInventory seat : allSeats) {
            if (seat.getStatus() == SeatStatus.LOCKED &&
                    seat.getLockExpirationTime() != null &&
                    seat.getLockExpirationTime().isBefore(now)) {

                System.out.println("⏰ Scheduler: Releasing expired lock on seat " + seat.getSeatNumber() + " for show " + seat.getShowId());

                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setLockExpirationTime(null);
                seatInventoryRepository.save(seat);
            }
        }
    }
}