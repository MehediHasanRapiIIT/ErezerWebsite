package com.erezer.dto.response;

import com.erezer.entity.DiscountScope;
import com.erezer.entity.DiscountType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DiscountResponse(
        UUID id,
        String name,
        DiscountScope scope,
        UUID categoryId,
        UUID productId,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        BigDecimal minProductPrice,
        boolean applyToSubCats,
        Instant startDate,
        Instant endDate,
        boolean isActive,
        Instant createdAt
) {
}
