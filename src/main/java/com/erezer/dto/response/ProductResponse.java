package com.erezer.dto.response;

import com.erezer.entity.ProductGender;
import com.erezer.entity.ProductStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String slug,
        String shortDescription,
        String brand,
        ProductGender gender,
        ProductStatus status,
        boolean featured,
        String[] tags,
        CategoryTreeResponse category,
        PricingDTO pricing,
        List<VariantResponse> variants,
        List<ProductImageResponse> images,
        Instant createdAt
) {
}
