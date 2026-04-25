package com.erezer.dto.request;

import com.erezer.entity.CouponType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateCouponRequest(
        @NotBlank @Size(max = 50) String code,
        @NotNull CouponType couponType,
        @NotNull @DecimalMin("0.01") BigDecimal discountValue,
        BigDecimal maxDiscount,
        BigDecimal minOrderAmount,
        Integer maxUses,
        @Min(1) int maxUsesPerUser,
        Instant validFrom,
        Instant validUntil
) {
}
