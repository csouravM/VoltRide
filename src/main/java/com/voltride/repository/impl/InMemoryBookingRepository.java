package com.voltride.repository.impl;

import com.voltride.domain.Booking;
import com.voltride.exception.BookingConflictException;
import com.voltride.repository.BookingRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, VehicleSchedule> schedules = new ConcurrentHashMap<>();

    @Override
    public Booking reserve(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking must not be null");
        }

        VehicleSchedule schedule = schedules.computeIfAbsent(booking.vehicleId(), vehicleId -> new VehicleSchedule());

        schedule.lock.lock();

        try {

            boolean overlapping = schedule.bookings.stream().anyMatch(existingBooking -> existingBooking.overlaps(booking.startTime(), booking.endTime()));

            if (overlapping) {
                throw new BookingConflictException(booking.vehicleId(), booking.startTime(), booking.endTime());
            }

            schedule.bookings.add(booking);

            return booking;
        } finally {
            schedule.lock.unlock();
        }
    }

    @Override
    public List<Booking> findByVehicleId(String vehicleId) {

        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID must not be null or blank");
        }

        VehicleSchedule schedule = schedules.get(vehicleId);

        if (schedule == null) {
            return List.of();
        }

        schedule.lock.lock();
        try {
            return List.copyOf(schedule.bookings);
        }finally {
            schedule.lock.unlock();
        }
    }


    private static final class VehicleSchedule {

        private final ReentrantLock lock = new ReentrantLock();

        private final List<Booking> bookings = new ArrayList<>();
    }
}

