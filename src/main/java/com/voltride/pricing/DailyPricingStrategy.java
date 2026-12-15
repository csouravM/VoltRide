package com.voltride.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

public class DailyPricingStrategy implements PricingStrategy {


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


        // Step 3: Calculate billable days
        long completeDays = duration.toDays();

        Duration remainingDuration = duration.minusDays(completeDays);

        long billableDays = remainingDuration.isZero() ? completeDays : completeDays + 1;

        // Step 4: Calculate daily rate

        BigDecimal dailyRate = hourlyRate.multiply(BigDecimal.valueOf(24));

        // Step 5: Calculate total price

        BigDecimal totalPrice = dailyRate.multiply(BigDecimal.valueOf(billableDays)).setScale(2, RoundingMode.HALF_UP);

        // Step 6: Return PricingResult

        return new PricingResult(billableDays, dailyRate, totalPrice);


    }
}
