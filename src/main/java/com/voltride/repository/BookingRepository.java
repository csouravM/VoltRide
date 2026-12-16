package com.voltride.repository;

import com.voltride.domain.Booking;

import java.util.List;

public interface BookingRepository {

    Booking reserve(Booking booking);

    List<Booking> findByVehicleId(String vehicleId);
}
