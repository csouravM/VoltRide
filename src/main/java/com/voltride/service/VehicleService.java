package com.voltride.service;

import com.voltride.common.SortDirection;
import com.voltride.common.VehicleStatus;
import com.voltride.domain.GeoLocation;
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

    public List<Vehicle> findAvailableVehicles() {
        return List.copyOf(vehicleRepository.findVehiclesByStatus(VehicleStatus.AVAILABLE));
    }

    public List<Vehicle> findVehiclesByLocation(String location) {
        String validatedLocation = validateVehicleLocation(location);
        return List.copyOf(vehicleRepository.findVehiclesByLocation(validatedLocation));
    }

    public List<Vehicle> findVehiclesByStatus(VehicleStatus status) {
        validateVehicleStatus(status);
        return List.copyOf(vehicleRepository.findVehiclesByStatus(status));
    }

    public List<Vehicle> findAvailableVehiclesByLocation(String location) {
        return findVehiclesByLocation(location).stream().filter(v -> v.getStatus().equals(VehicleStatus.AVAILABLE)).toList();
    }

    public List<Vehicle> getVehiclesSortedByRate(SortDirection direction){
        return List.copyOf(vehicleRepository.findVehiclesSortedByRate(direction));
    }

    public List<Vehicle> findAvailableVehiclesSortedByRate(SortDirection direction){
        return List.copyOf(vehicleRepository.findVehiclesByStatusSortedByRate(VehicleStatus.AVAILABLE, direction));
    }

    public List<Vehicle> findAvailableVehiclesByLocationSortedByRate(String location, SortDirection direction){
        String validatedLocation = validateVehicleLocation(location);
        return List.copyOf(vehicleRepository.findVehiclesByLocationAndStatusSortedByRate(validatedLocation, VehicleStatus.AVAILABLE, direction));
    }

    public List<Vehicle> findNearbyVehicles(GeoLocation location, double radiusKm) {
        validateRadius(radiusKm);
        validateSearchOrigin(location);
        return vehicleRepository.findVehiclesWithinRadius(location, radiusKm);
    }

    public List<Vehicle> findNearbyAvailableVehicles(GeoLocation location, double radiusKm) {
        validateRadius(radiusKm);
        validateSearchOrigin(location);
        return vehicleRepository.findVehiclesByStatusWithinRadius(VehicleStatus.AVAILABLE, location, radiusKm);
    }

    private static void validateVehicleStatus(VehicleStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Vehicle Status must not be null");
        }
    }

    private static String validateVehicleLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Vehicle location must not be null or blank");
        }
        return location.strip();
    }

    private static void validateRadius(double radiusKm) {
        if (!Double.isFinite(radiusKm) || radiusKm <= 0.0) {
            throw new IllegalArgumentException("Please input a valid radius value");
        }
    }

    private static void validateSearchOrigin(GeoLocation location) {
        if (location == null) {
            throw new IllegalArgumentException("Search origin must not be null");
        }
    }


}
