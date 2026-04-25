package com.erezer.dto.request;

import com.erezer.entity.ProductGender;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductRequest(
        @Size(max = 200) String name,
        String description,
        @Size(max = 500) String shortDescription,
        @DecimalMin("0.0") BigDecimal basePrice,
        UUID categoryId,
        String brand,
        ProductGender gender,
        boolean featured,
        String[] tags
) {
}
