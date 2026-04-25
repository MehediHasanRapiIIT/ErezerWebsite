package com.erezer.dto.request;

import com.erezer.entity.ProductGender;
import com.erezer.entity.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateProductRequest(
        @NotBlank @Size(max = 200) String name,
        String slug,
        @NotBlank String description,
        @Size(max = 500) String shortDescription,
        @NotNull @DecimalMin("0.0") BigDecimal basePrice,
        @NotNull UUID categoryId,
        String brand,
        ProductGender gender,
        ProductStatus status,
        boolean featured,
        String[] tags,
        List<CreateVariantRequest> variants
) {
}
