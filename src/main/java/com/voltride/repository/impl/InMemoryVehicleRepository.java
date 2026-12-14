package com.voltride.repository.impl;

import com.voltride.domain.Vehicle;
import com.voltride.exception.DuplicateVehicleIdException;
import com.voltride.repository.VehicleRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryVehicleRepository implements VehicleRepository {

    private final Map<String, Vehicle> vehicleStore = new HashMap<>();

    @Override
    public void save(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle must not be null");
        }
        String vehicleId = vehicle.getVehicleId();
        Vehicle existingVehicle = vehicleStore.putIfAbsent(vehicleId, vehicle);
        if (existingVehicle != null) {
            throw new DuplicateVehicleIdException(vehicleId);
        }
    }

    @Override
    public Optional<Vehicle> findById(String vehicleId) {
        validateVehicleId(vehicleId);
        return Optional.ofNullable(vehicleStore.get(vehicleId));
    }

    @Override
    public List<Vehicle> findAll() {
        return List.copyOf(vehicleStore.values());
    }

    @Override
    public boolean existsById(String vehicleId) {
        validateVehicleId(vehicleId);
        return vehicleStore.containsKey(vehicleId);
    }

    @Override
    public int count() {
        return vehicleStore.size();
    }

    private static void validateVehicleId(String vehicleId) {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID must not be null or blank");
        }
    }
}
