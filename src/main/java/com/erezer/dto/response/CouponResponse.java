package com.erezer.dto.response;

import com.erezer.entity.CouponType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CouponResponse(
        UUID id,
        String code,
        CouponType couponType,
        BigDecimal discountValue,
        BigDecimal maxDiscount,
        BigDecimal minOrderAmount,
        Integer maxUses,
        int maxUsesPerUser,
        int usedCount,
        Instant validFrom,
        Instant validUntil,
        boolean isActive,
        Instant createdAt
) {
}
