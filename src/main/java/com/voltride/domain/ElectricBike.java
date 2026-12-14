package com.voltride.domain;

import java.math.BigDecimal;

public class ElectricBike extends Vehicle {

    private final int numberOfGears;
    private final boolean pedalAssist;
    private boolean helmetIncluded;

    public ElectricBike(String vehicleId, String brand, String model, BigDecimal rentalPricePerHour, int batteryPercentage, String location, int numberOfGears, boolean pedalAssist, GeoLocation geoLocation) {
        super(vehicleId, brand, model, rentalPricePerHour, batteryPercentage, location, geoLocation);

        validateNumberOfGears(numberOfGears);

        this.numberOfGears = numberOfGears;
        this.pedalAssist = pedalAssist;
        this.helmetIncluded = true;
    }

    public int getNumberOfGears() {
        return numberOfGears;
    }

    public boolean isPedalAssist() {
        return pedalAssist;
    }

    public boolean isHelmetIncluded() {
        return helmetIncluded;
    }

    public void setHelmetIncluded(boolean helmetIncluded) {
        this.helmetIncluded = helmetIncluded;
    }

    private static void validateNumberOfGears(int numberOfGears) {
        if (numberOfGears < 1) {
            throw new IllegalArgumentException(
                    "The number of gears must be greater than or equal to 1");
        }
    }

    @Override
    public String toString() {
        return "ElectricBike{" +
                super.describeVehicleFields() +
                ", numberOfGears=" + numberOfGears +
                ", pedalAssist=" + pedalAssist +
                ", helmetIncluded=" + helmetIncluded +
                '}';
    }
}
