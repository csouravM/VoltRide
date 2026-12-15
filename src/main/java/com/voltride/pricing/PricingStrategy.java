package com.voltride.pricing;

import java.math.BigDecimal;
import java.time.Duration;

@FunctionalInterface
public interface PricingStrategy {
    PricingResult calculatePrice(
            Duration duration,
            BigDecimal hourlyRate
    );
}
