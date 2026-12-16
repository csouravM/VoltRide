package com.voltride.domain;

import com.voltride.common.BookingStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record Booking(UUID bookingId, String customerId, String vehicleId, LocalDateTime startTime,
                      LocalDateTime endTime, BookingStatus status) {

    public Booking {

        if (bookingId == null) {
            throw new IllegalArgumentException("Booking ID must not be null");
        }

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be null or empty");
        }
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID must not be null or blank");
        }
        if (startTime == null) {
            throw new IllegalArgumentException("start time must not be null");
        }

        if (endTime == null) {
            throw new IllegalArgumentException("end time must not be null");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        if (status == null) {
            throw new IllegalArgumentException("Booking status must not be null");
        }
    }

    public boolean overlaps(
            LocalDateTime requestedStartTime,
            LocalDateTime requestedEndTime
    ) {
        if (requestedStartTime == null) {
            throw new IllegalArgumentException("start time must not be null");
        }

        if (requestedEndTime == null) {
            throw new IllegalArgumentException("end time must not be null");
        }

        if (!requestedEndTime.isAfter(requestedStartTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        return requestedStartTime.isBefore(this.endTime) && requestedEndTime.isAfter(this.startTime);
    }
}
