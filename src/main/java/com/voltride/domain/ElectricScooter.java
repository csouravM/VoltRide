package com.voltride.domain;

import java.math.BigDecimal;

public class ElectricScooter extends Vehicle {

    private final int storageCapacityLitres;
    private final int maxSpeedKmph;
    private boolean helmetIncluded;

    public ElectricScooter(String vehicleId, String brand, String model, BigDecimal rentalPricePerHour, int batteryPercentage, String location, int storageCapacityLitres, int maxSpeedKmph, GeoLocation geoLocation) {

        super(vehicleId, brand, model, rentalPricePerHour, batteryPercentage, location, geoLocation);

        validateStorageCapacity(storageCapacityLitres);
        validateMaxSpeedKmph(maxSpeedKmph);

        this.storageCapacityLitres = storageCapacityLitres;
        this.maxSpeedKmph = maxSpeedKmph;
        this.helmetIncluded = true;
    }

    public int getStorageCapacityLitres() {
        return storageCapacityLitres;
    }

    public int getMaxSpeedKmph() {
        return maxSpeedKmph;
    }

    public boolean isHelmetIncluded() {
        return helmetIncluded;
    }

    public void setHelmetIncluded(boolean helmetIncluded) {
        this.helmetIncluded = helmetIncluded;
    }

    private static void validateStorageCapacity(int storageCapacityLitres) {
        if (storageCapacityLitres < 0) {
            throw new IllegalArgumentException(
                    "Storage Capacity must be greater than or equal to zero");
        }
    }

    private static void validateMaxSpeedKmph(int maxSpeedKmph) {
        if (maxSpeedKmph <= 0) {
            throw new IllegalArgumentException(
                    "Max Speed must be positive");
        }
    }

    @Override
    public String toString() {
        return "ElectricScooter{" +
                super.describeVehicleFields() +
                ", storageCapacityLitres=" + storageCapacityLitres +
                ", maxSpeedKmph=" + maxSpeedKmph +
                ", helmetIncluded=" + helmetIncluded +
                '}';
    }
}
