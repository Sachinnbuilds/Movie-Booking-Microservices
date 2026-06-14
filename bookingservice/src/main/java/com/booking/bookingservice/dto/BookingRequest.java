package com.booking.bookingservice.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingRequest {
    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotBlank(message = "Seat number is required")
    private String seatNumber;
}