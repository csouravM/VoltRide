package com.voltride.repository;


import com.voltride.common.SortDirection;
import com.voltride.common.VehicleStatus;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;

import java.util.List;
import java.util.Optional;


public interface VehicleRepository {

    /**
     * Registers a new vehicle.
     *
     * <p>If a vehicle with the same ID is already registered, the repository
     * must reject the registration and leave the existing vehicle unchanged.
     *
     * @param vehicle the vehicle to register
     */
    void save(Vehicle vehicle);

    /**
     * Retrieve a vehicle using its unique ID
     */
    Optional<Vehicle> findById(String vehicleId);

    /**
     * Retrieve all registered vehicles
     */
    List<Vehicle> findAll();

    /**
     * Check whether a vehicle exists
     */
    boolean existsById(String vehicleId);

    /**
     * Return the total number of vehicles
     */
    int count();

    List<Vehicle> findVehiclesByStatus(VehicleStatus status);

    void updateStatus(String vehicleId, VehicleStatus status);

    List<Vehicle> findVehiclesByLocation(String location);

    void updateLocation(String vehicleId, String location);

    List<Vehicle> findVehiclesSortedByRate(SortDirection direction);

    List<Vehicle> findVehiclesByStatusSortedByRate(VehicleStatus status, SortDirection direction);

    List<Vehicle> findVehiclesByLocationAndStatusSortedByRate(String location, VehicleStatus status, SortDirection direction);

    List<Vehicle> findVehiclesWithinRadius(GeoLocation location, double radiusKm);

    List<Vehicle> findVehiclesByStatusWithinRadius(VehicleStatus status, GeoLocation location, double radiusKm);

}
