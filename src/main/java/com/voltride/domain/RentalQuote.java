package com.voltride.domain;

import com.voltride.common.PricingPlan;
import com.voltride.pricing.PricingResult;

import java.time.Duration;
import java.time.LocalDateTime;

public record RentalQuote(
        String vehicleId,
        PricingPlan pricingPlan,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Duration duration,
        PricingResult pricingResult
) {

    public RentalQuote {
        if(vehicleId == null || vehicleId.isBlank()){
            throw new IllegalArgumentException("Vehicle ID must not be null or empty");
        }

        if (pricingPlan == null){
            throw new IllegalArgumentException("Pricing Plan must not be null");
        }

        if(startTime == null){
            throw new IllegalArgumentException("start time must not be null");
        }

        if(endTime == null ){
            throw new IllegalArgumentException("end time must not be null");
        }

        if(!endTime.isAfter(startTime)){
            throw new IllegalArgumentException("End time must be after start time");
        }

        if (duration == null || !duration.isPositive()) {
            throw new IllegalArgumentException("Rental duration must be greater than zero!");
        }

        if (!duration.equals(Duration.between(startTime, endTime))) {
            throw new IllegalArgumentException(
                    "Rental duration must match the start and end times");
        }

        if (pricingResult == null){
            throw new IllegalArgumentException("Pricing Result must not be null");
        }
        Duration billingPeriod = switch (pricingPlan) {
            case HOURLY -> Duration.ofHours(1);
            case DAILY -> Duration.ofHours(24);
        };

        long completePeriods = duration.dividedBy(billingPeriod);
        long expectedUnits = duration.equals(billingPeriod.multipliedBy(completePeriods))
                ? completePeriods
                : completePeriods + 1;

        if (pricingResult.billableUnits() != expectedUnits) {
            throw new IllegalArgumentException(
                    "Billable units must match the pricing plan and rental duration");
        }
    }
}