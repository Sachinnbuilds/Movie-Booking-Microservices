package com.booking.bookingservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShowDTO {
    private Long id;
    private String movieTitle;
    private String theatreName;
    private LocalDateTime showTime;
    private Double ticketPrice;
}