package com.erezer.dto.response;

import java.math.BigDecimal;

public record CouponValidationResult(
        String code,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        String message
) {
}
