package com.voltride;

import com.voltride.domain.ElectricBike;
import com.voltride.domain.ElectricScooter;
import com.voltride.domain.GeoLocation;
import com.voltride.domain.Vehicle;
import com.voltride.repository.VehicleRepository;
import com.voltride.repository.impl.InMemoryVehicleRepository;
import com.voltride.service.VehicleService;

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

        GeoLocation location1 = new GeoLocation(22.789, 87.19);
        GeoLocation location2 = new GeoLocation(26.999, 167.419);
        GeoLocation location3 = new GeoLocation(35.982, 48.75);
        ElectricScooter scooter1 = new ElectricScooter(
                "SC-001", "Ather", "450X",
                new BigDecimal("120.00"), 85, "Downtown Hub",
                22, 90, location2
        );

        ElectricScooter scooter2 = new ElectricScooter(
                "SC-002", "TVS", "iQube",
                new BigDecimal("100.00"), 70, "Station Hub",
                17, 75, location3
        );

        ElectricBike bike = new ElectricBike(
                "BK-001", "Hero Lectro", "C5",
                new BigDecimal("60.00"), 95, "Downtown Hub",
                1, true, location3
        );


        vehicles.add(scooter1);
        vehicles.add(scooter2);
        vehicles.add(bike);

        VehicleRepository repo = new InMemoryVehicleRepository();

        VehicleService service = new VehicleService(repo);

        for (Vehicle vehicle : vehicles) {

            service.registerVehicle(vehicle);
            System.out.println("All registered vehicles:-> " + service.getAllVehicles());
            System.out.println("Finding vehicle with id-" + vehicle.getVehicleId() + " ->" + service.getVehicleById(vehicle.getVehicleId()));
            System.out.println("Check if a vehicle exists or not with id-" +
                    vehicle.getVehicleId() + " ->"
                    + service.isVehicleRegistered(vehicle.getVehicleId()));
        }

        System.out.println("Total registered vehicles: " + service.getVehicleCount());
    }
}
