package com.erezer.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record PricingDTO(
        BigDecimal basePrice,
        BigDecimal discountedPrice,
        Integer discountPercentage,
        BigDecimal savingsAmount,
        String activeDiscountName,
        Instant discountEndsAt
) {
    public static PricingDTO noDiscount(BigDecimal basePrice) {
        return new PricingDTO(basePrice, null, null, null, null, null);
    }
}
