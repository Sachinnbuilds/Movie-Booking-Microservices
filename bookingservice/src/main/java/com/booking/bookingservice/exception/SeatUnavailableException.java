package com.booking.bookingservice.exception;

public class SeatUnavailableException extends RuntimeException {
    public String getMessage() {
        return super.getMessage();
    }
    public SeatUnavailableException(String message) {
        super(message);
    }
}