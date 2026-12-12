package com.voltride;

import com.voltride.domain.ElectricBike;
import com.voltride.domain.ElectricScooter;
import com.voltride.domain.Vehicle;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VoltRideApplication {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("          Welcome to VoltRide");
        System.out.println("     Electric Vehicle Rental System");
        System.out.println("========================================");

        List<Vehicle> vehicles = new ArrayList<>();

        ElectricScooter scooter1 = new ElectricScooter(
                "SC-001", "Ather", "450X",
                new BigDecimal("120.00"), 85, "Downtown Hub",
                22, 90
        );

        ElectricScooter scooter2 = new ElectricScooter(
                "SC-002", "TVS", "iQube",
                new BigDecimal("100.00"), 70, "Station Hub",
                17, 75
        );

        ElectricBike bike = new ElectricBike(
                "BK-001", "Hero Lectro", "C5",
                new BigDecimal("60.00"), 95, "Downtown Hub",
                1, true
        );

//        System.out.println("scooter1-->>"+scooter1);
//        System.out.println("scooter2-->>"+scooter2);
//        System.out.println("bike-->>"+bike);

        vehicles.add(scooter1);
        vehicles.add(scooter2);
        vehicles.add(bike);

        System.out.println("Total registered vehicles: " + vehicles.size());
    }
}
