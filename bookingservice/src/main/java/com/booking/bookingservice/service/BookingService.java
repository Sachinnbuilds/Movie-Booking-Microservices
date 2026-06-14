package com.booking.bookingservice.service;
import com.booking.bookingservice.client.MovieCatalogClient;
import com.booking.bookingservice.dto.BookingRequest;
import com.booking.bookingservice.dto.ShowDTO;
import com.booking.bookingservice.entity.*;
import com.booking.bookingservice.repository.BookingRepository;
import com.booking.bookingservice.repository.SeatInventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.booking.bookingservice.exception.SeatUnavailableException;
import java.time.LocalDateTime;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final SeatInventoryRepository seatInventoryRepository;
    private final MovieCatalogClient movieCatalogClient;

    public BookingService(BookingRepository bookingRepository,
                          SeatInventoryRepository seatInventoryRepository,
                          MovieCatalogClient movieCatalogClient) {
        this.bookingRepository = bookingRepository;
        this.seatInventoryRepository = seatInventoryRepository;
        this.movieCatalogClient = movieCatalogClient;
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {
        // 1. Fetch the seat from inventory
        SeatInventory seat = seatInventoryRepository.findByShowIdAndSeatNumber(request.getShowId(), request.getSeatNumber())
                .orElseThrow(() -> new RuntimeException("Seat not found or doesn't exist for this show"));

        LocalDateTime now = LocalDateTime.now();

        // 2. Check if seat is truly available (or if a previous lock expired)
        boolean isAvailable = seat.getStatus() == SeatStatus.AVAILABLE;
        boolean isLockExpired = seat.getStatus() == SeatStatus.LOCKED &&
                seat.getLockExpirationTime() != null &&
                seat.getLockExpirationTime().isBefore(now);

        if (!isAvailable && !isLockExpired) {
            throw new SeatUnavailableException("Seat is currently unavailable or locked by someone else!");
        }

        // 3. Talk across microservices to get show details (validation & pricing)
        ShowDTO showDetails = movieCatalogClient.getShowById(request.getShowId());

        // 4. Temporarily LOCK the seat for 5 minutes
        seat.setStatus(SeatStatus.LOCKED);
        seat.setLockExpirationTime(now.plusMinutes(5));
        seatInventoryRepository.save(seat);

        // 5. Create a PENDING booking record
        Booking booking = new Booking();
        booking.setShowId(request.getShowId());
        booking.setSeatNumber(request.getSeatNumber());
        booking.setTotalAmount(showDetails.getTicketPrice());
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(now);

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking confirmBooking(Long bookingId) {
        // 1. Find the booking record
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking record not found"));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException("Booking cannot be confirmed because it is already " + booking.getStatus());
        }

        // 2. Fetch the associated seat
        SeatInventory seat = seatInventoryRepository.findByShowIdAndSeatNumber(booking.getShowId(), booking.getSeatNumber())
                .orElseThrow(() -> new RuntimeException("Associated seat inventory not found"));

        // 3. Check if the lock has already expired before they managed to confirm
        if (seat.getLockExpirationTime() != null && seat.getLockExpirationTime().isBefore(LocalDateTime.now())) {
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);
            throw new RuntimeException("The seat reservation window has expired. Please try booking again.");
        }

        // 4. Update states to final confirmed positions
        seat.setStatus(SeatStatus.BOOKED);
        seat.setLockExpirationTime(null); // Clear expiration since it's permanently booked
        seatInventoryRepository.save(seat);

        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

}