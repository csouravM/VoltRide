package com.voltride.exception;

import java.time.LocalDateTime;

public class BookingConflictException extends RuntimeException {

    public BookingConflictException(String vehicleId, LocalDateTime startTime, LocalDateTime endTime) {
        super("Vehicle " + vehicleId + " is already booked during the requested period " + startTime + " to " + endTime + ".");
    }
}
