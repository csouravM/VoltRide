package com.voltride;

import com.voltride.common.PricingPlan;
import com.voltride.demo.BookingLoadTestDemo;
import com.voltride.demo.ConcurrentBookingDemo;
import com.voltride.domain.*;
import com.voltride.exception.VehicleNotFoundException;
import com.voltride.repository.BookingRepository;
import com.voltride.repository.VehicleRepository;
import com.voltride.repository.impl.InMemoryBookingRepository;
import com.voltride.repository.impl.InMemoryVehicleRepository;
import com.voltride.service.BookingService;
import com.voltride.service.RentalQuoteService;
import com.voltride.service.VehicleService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VoltRideApplication {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("          Welcome to VoltRide");
        System.out.println("     Electric Vehicle Rental System");
        System.out.println("========================================");

        // Step 1: Create vehicles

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

        // Step 2: Initialize repository and services

        VehicleRepository vehicleRepository = new InMemoryVehicleRepository();

        VehicleService service = new VehicleService(vehicleRepository);

        RentalQuoteService rentalQuoteService = new RentalQuoteService(vehicleRepository);

        // Step 3: Register all vehicles

        for (Vehicle vehicle : vehicles) {
            service.registerVehicle(vehicle);
        }

        System.out.println("Total registered vehicles: " + service.getVehicleCount());

        // Step 4: Define rental start time

        LocalDateTime startTime =
                LocalDateTime.of(2026, 12, 15, 10, 0);

        // Scenario 1: Hourly rental quote

        generateAndDisplayQuote(
                rentalQuoteService,
                "SC-002",
                startTime,
                startTime.plusHours(2).plusMinutes(30),
                PricingPlan.HOURLY
        );

        // Scenario 2: Daily rental quote

        generateAndDisplayQuote(
                rentalQuoteService,
                "SC-002",
                startTime,
                startTime.plusHours(26),
                PricingPlan.DAILY
        );

        // Scenario 3: Electric bike rental quote

        generateAndDisplayQuote(
                rentalQuoteService,
                "BK-001",
                startTime,
                startTime.plusHours(3),
                PricingPlan.HOURLY
        );

        // Scenario 4: Unknown vehicle

        generateAndDisplayQuote(
                rentalQuoteService,
                "SC-999",
                startTime,
                startTime.plusHours(2),
                PricingPlan.HOURLY
        );

        // Scenario 5: End time before start time

        generateAndDisplayQuote(
                rentalQuoteService,
                "SC-001",
                startTime,
                startTime.minusHours(2),
                PricingPlan.HOURLY
        );

        // Scenario 6: Start time equals end time

        generateAndDisplayQuote(
                rentalQuoteService,
                "SC-001",
                startTime,
                startTime,
                PricingPlan.HOURLY
        );

        // Scenario 7: Invalid pricing plan

        generateAndDisplayQuote(
                rentalQuoteService,
                "SC-001",
                startTime,
                startTime.plusHours(2),
                null
        );

        BookingRepository bookingRepository =
                new InMemoryBookingRepository();

        BookingService bookingService =
                new BookingService(
                        bookingRepository,
                        vehicleRepository
                );

        System.out.println(
                "\n========== SAFE BOOKING DEMONSTRATION =========="
        );

        ConcurrentBookingDemo.run(
                bookingService,
                bookingRepository
        );

        // VR-005 - Concurrent Booking Load Test
        BookingLoadTestDemo.run(vehicleRepository);

        System.out.println("\n========================================");
        System.out.println("       VoltRide Demonstration Ended");
        System.out.println("========================================");
    }

    private static void generateAndDisplayQuote(
            RentalQuoteService rentalQuoteService,
            String vehicleId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            PricingPlan pricingPlan
    ) {

        try {

            RentalQuote quote = rentalQuoteService.generateQuote(
                    vehicleId,
                    startTime,
                    endTime,
                    pricingPlan
            );

            displayQuote(quote);

        } catch (IllegalArgumentException |
                 VehicleNotFoundException e) {

            System.out.println("\n========================================");
            System.out.println("       RENTAL QUOTE FAILED");
            System.out.println("========================================");
            System.out.println("Vehicle ID: " + vehicleId);
            System.out.println("Reason: " + e.getMessage());
            System.out.println("========================================");
        }
    }

    private static void displayQuote(RentalQuote quote) {

        String billingUnit = switch (quote.pricingPlan()) {
            case HOURLY -> "hour";
            case DAILY -> "day";
        };

        long billableUnits = quote.pricingResult().billableUnits();

        String billingUnitLabel = billableUnits == 1
                ? billingUnit
                : billingUnit + "s";

        System.out.println("\n========================================");
        System.out.println("         VOLTRIDE RENTAL QUOTE");
        System.out.println("========================================");

        System.out.println("Vehicle ID      : " + quote.vehicleId());

        System.out.println("Pricing Plan    : " + quote.pricingPlan());

        System.out.println("Start Time      : " + quote.startTime());

        System.out.println("End Time        : " + quote.endTime());

        System.out.println("Actual Duration : " + quote.duration());

        System.out.println("Billable Units  : " + billableUnits + " " + billingUnitLabel);

        System.out.println("Applicable Rate : INR " + quote.pricingResult().applicableRate().toPlainString() + "/" + billingUnit);

        System.out.println("----------------------------------------");

        System.out.println("Total Price     : INR " + quote.pricingResult().totalPrice().toPlainString());

        System.out.println("========================================");
    }
}