package com.voltride.domain;

import com.voltride.common.VehicleStatus;

import java.math.BigDecimal;

public abstract class Vehicle {
    private final String vehicleId;
    private final String brand;
    private final String model;
    private BigDecimal rentalPricePerHour;
    private int batteryPercentage;
    private String location;
    private VehicleStatus status;


    public Vehicle(String vehicleId, String brand, String model, BigDecimal rentalPricePerHour, int batteryPercentage, String location) {

        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID must not be blank");
        }

        validateRentalPrice(rentalPricePerHour);
        validateBatteryPercentage(batteryPercentage);

        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.rentalPricePerHour = rentalPricePerHour;
        this.batteryPercentage = batteryPercentage;
        this.location = location;
        this.status = VehicleStatus.AVAILABLE;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public BigDecimal getRentalPricePerHour() {
        return rentalPricePerHour;
    }

    public int getBatteryPercentage() {
        return batteryPercentage;
    }

    public String getLocation() {
        return location;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setRentalPricePerHour(BigDecimal rentalPricePerHour) {
        validateRentalPrice(rentalPricePerHour);
        this.rentalPricePerHour = rentalPricePerHour;
    }

    public void setBatteryPercentage(int batteryPercentage) {
        validateBatteryPercentage(batteryPercentage);
        this.batteryPercentage = batteryPercentage;
    }

    public void setStatus(VehicleStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Vehicle status is required");
        }
        this.status = status;
    }

    public void setLocation(String location) {
        this.location = location;
    }


    private static void validateRentalPrice(BigDecimal rentalPricePerHour) {
        if (rentalPricePerHour == null || rentalPricePerHour.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Rental price must be greater than zero");
        }
    }

    private static void validateBatteryPercentage(int batteryPercentage) {
        if (batteryPercentage < 0 || batteryPercentage > 100) {
            throw new IllegalArgumentException(
                    "Battery percentage must be between 0 and 100");
        }
    }

    protected final String describeVehicleFields() {
        return "vehicleId='" + vehicleId + '\'' +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", rentalPricePerHour=" + rentalPricePerHour +
                ", batteryPercentage=" + batteryPercentage +
                ", location='" + location + '\'' +
                ", status=" + status;
    }

    @Override
    public String toString() {
        return "Vehicle{" + describeVehicleFields() + '}';
    }
}
