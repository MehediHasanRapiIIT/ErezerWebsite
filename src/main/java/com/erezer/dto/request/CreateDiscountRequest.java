package com.erezer.dto.request;

import com.erezer.entity.DiscountScope;
import com.erezer.entity.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreateDiscountRequest(
        @NotBlank String name,
        @NotNull DiscountScope scope,
        UUID categoryId,
        UUID productId,
        @NotNull DiscountType discountType,
        @NotNull @DecimalMin("0.01") BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        BigDecimal minProductPrice,
        boolean applyToSubCats,
        Instant startDate,
        Instant endDate
) {
}
