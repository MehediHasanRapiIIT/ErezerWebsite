package com.erezer.dto.response;

import java.time.Instant;
import java.util.UUID;

public record CouponUsageResponse(
        UUID id,
        UUID userId,
        String userEmail,
        UUID orderId,
        Instant usedAt
) {
}
