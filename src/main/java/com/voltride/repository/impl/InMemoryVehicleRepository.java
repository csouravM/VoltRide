package com.voltride.repository.impl;

import com.voltride.common.SortDirection;
import com.voltride.common.VehicleStatus;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;
import com.voltride.exception.DuplicateVehicleIdException;
import com.voltride.repository.VehicleRepository;
import com.voltride.util.DistanceCalculator;

import java.util.*;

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

    @Override
    public List<Vehicle> findVehiclesByStatus(VehicleStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Vehicle status must not be null");
        }
        return vehicleStore.values().stream().filter(v -> v.getStatus().equals(status)).toList();
    }

    @Override
    public void updateStatus(String vehicleId, VehicleStatus status) {
        requireVehicle(vehicleId).setStatus(status);
    }

    @Override
    public List<Vehicle> findVehiclesByLocation(String location) {
        return vehicleStore.values().stream()
                .filter(vehicle -> {
                    String storedLocation = vehicle.getLocation();
                    return storedLocation != null
                            && storedLocation.equalsIgnoreCase(location);
                })
                .toList();
    }

    @Override
    public void updateLocation(String vehicleId, String location) {
        Vehicle vehicle = requireVehicle(vehicleId);

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Vehicle location must not be null or blank");
        }

        vehicle.setLocation(location.strip());
    }

    @Override
    public List<Vehicle> findVehiclesSortedByRate(SortDirection direction) {
        return findAll().stream().sorted(getRentalPriceComparator(direction)).toList();
    }

    @Override
    public List<Vehicle> findVehiclesByStatusSortedByRate(VehicleStatus status, SortDirection direction) {
        return findVehiclesByStatus(status).stream().sorted(getRentalPriceComparator(direction)).toList();
    }

    @Override
    public List<Vehicle> findVehiclesByLocationAndStatusSortedByRate(String location, VehicleStatus status, SortDirection direction) {
        return findVehiclesByLocation(location)
                .stream().
                filter(vehicle -> vehicle.getStatus() == status)
                .sorted(getRentalPriceComparator(direction))
                .toList();
    }

    @Override
    public List<Vehicle> findVehiclesWithinRadius(GeoLocation location, double radiusKm) {
        return findAll().stream().filter(v -> DistanceCalculator.calculateDistance(location, v.getGeoLocation()) <= radiusKm).toList();
    }

    @Override
    public List<Vehicle> findVehiclesByStatusWithinRadius(VehicleStatus status, GeoLocation location, double radiusKm) {
        return findVehiclesByStatus(status).stream().filter(v -> DistanceCalculator.calculateDistance(location, v.getGeoLocation()) <= radiusKm).toList();
    }

    private Comparator<Vehicle> getRentalPriceComparator(SortDirection direction) {
        if (direction == null) {
            throw new IllegalArgumentException("Sort direction must not be null");
        }

        Comparator<Vehicle> byPrice = Comparator.comparing(Vehicle::getRentalPricePerHour);

        Comparator<Vehicle> byDirectedPrice = switch (direction) {
            case ASC -> byPrice;
            case DESC -> byPrice.reversed();
        };

        return byDirectedPrice.thenComparing(Vehicle::getVehicleId);
    }

    private Vehicle requireVehicle(String vehicleId) {
        return findById(vehicleId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Vehicle not found: " + vehicleId));
    }

    private static void validateVehicleId(String vehicleId) {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID must not be null or blank");
        }
    }
}
