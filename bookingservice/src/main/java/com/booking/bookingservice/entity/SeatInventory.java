package com.booking.bookingservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "seat_inventories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatInventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long showId; // References the show from Movie Catalog Service
    private String seatNumber; // e.g., "A1", "A2"

    @Enumerated(EnumType.STRING)
    private SeatStatus status;

    private LocalDateTime lockExpirationTime; // Used for handling timeouts
}
