package com.voltride.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

public class HourlyPricingStrategy implements PricingStrategy {

    @Override
    public PricingResult calculatePrice(Duration duration, BigDecimal hourlyRate) {

        // Step 1: Validate duration
        if (duration == null || !duration.isPositive()) {
            throw new IllegalArgumentException("Rental duration must be greater than zero!");
        }

        // Step 2: Validate hourly rate
        if (hourlyRate == null || hourlyRate.signum() <= 0) {
            throw new IllegalArgumentException("Hourly rate must be greater than zero");
        }

        // Step 3: Calculate billable hours
        long completeHours = duration.toHours();

        Duration remainingDuration = duration.minusHours(completeHours);

        long billableHours = remainingDuration.isZero() ? completeHours : completeHours + 1;

        // Step 4: Calculate total price

        BigDecimal totalPrice = hourlyRate.multiply(BigDecimal.valueOf(billableHours)).setScale(2, RoundingMode.HALF_UP);

        // Step 5: Return PricingResult

        return new PricingResult(billableHours, hourlyRate, totalPrice);
    }
}