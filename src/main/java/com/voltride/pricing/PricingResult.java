package com.voltride.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record PricingResult(long billableUnits, BigDecimal applicableRate, BigDecimal totalPrice) {

    public PricingResult {

        if (billableUnits <= 0) {
            throw new IllegalArgumentException("Billable units must be greater than zero");
        }

        if (applicableRate == null || applicableRate.signum() <= 0) {
            throw new IllegalArgumentException("Applicable rate must be greater than zero");
        }

        if (totalPrice == null || totalPrice.signum() < 0) {
            throw new IllegalArgumentException("Total price must not be null or negative");
        }
        if (totalPrice.scale() != 2) {
            throw new IllegalArgumentException("Total price must have exactly two decimal places");
        }

        BigDecimal expectedTotal = applicableRate
                .multiply(BigDecimal.valueOf(billableUnits))
                .setScale(2, RoundingMode.HALF_UP);

        if (totalPrice.compareTo(expectedTotal) != 0) {
            throw new IllegalArgumentException(
                    "Total price must match the billable units multiplied by the applicable rate");
        }
    }
}