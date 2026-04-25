package com.erezer.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record VariantResponse(
        UUID id,
        String sku,
        String size,
        String color,
        String colorHex,
        int stockQuantity,
        BigDecimal additionalPrice,
        boolean isActive,
        List<ProductImageResponse> images
) {
}
