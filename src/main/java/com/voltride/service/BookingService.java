package com.voltride.service;

import com.voltride.common.BookingStatus;
import com.voltride.domain.Booking;
import com.voltride.exception.VehicleNotFoundException;
import com.voltride.repository.BookingRepository;
import com.voltride.repository.VehicleRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;


    public BookingService(BookingRepository bookingRepository, VehicleRepository vehicleRepository) {
        if (bookingRepository == null) {
            throw new IllegalArgumentException("Booking repository must not be null");
        }
        if (vehicleRepository == null) {
            throw new IllegalArgumentException("Vehicle repository must not be null");
        }
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public Booking createBooking(String customerId, String vehicleId, LocalDateTime startTime, LocalDateTime endTime) {

        Booking booking = new Booking(UUID.randomUUID(), customerId, vehicleId, startTime, endTime, BookingStatus.CONFIRMED);

        vehicleRepository.findById(vehicleId).orElseThrow(() -> new VehicleNotFoundException(vehicleId));
        return bookingRepository.reserve(booking);
    }


}
