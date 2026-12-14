package com.voltride.exception;

public class DuplicateVehicleIdException extends RuntimeException {

    public DuplicateVehicleIdException(String vehicleId) {
        super("Vehicle already exists with ID: " + vehicleId);
    }
}
