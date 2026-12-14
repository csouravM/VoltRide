package com.voltride.service;

import com.voltride.domain.Vehicle;
import com.voltride.repository.VehicleRepository;

import java.util.List;
import java.util.Optional;

public class VehicleService {
    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        if (vehicleRepository == null) {
            throw new IllegalArgumentException("Vehicle repository must not be null");
        }
        this.vehicleRepository = vehicleRepository;
    }

    public void registerVehicle(Vehicle vehicle) {
        vehicleRepository.save(vehicle);
    }

    public Optional<Vehicle> getVehicleById(String vehicleId) {
        return vehicleRepository.findById(vehicleId);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public boolean isVehicleRegistered(String vehicleId) {
        return vehicleRepository.existsById(vehicleId);
    }

    public int getVehicleCount() {
        return vehicleRepository.count();
    }


}
