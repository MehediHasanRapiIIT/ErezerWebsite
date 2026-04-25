package com.erezer.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateVariantRequest(
        @NotBlank @Size(max = 100) String sku,
        @Size(max = 20) String size,
        @Size(max = 50) String color,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "colorHex must be a valid hex color")
        String colorHex,
        @Min(0) int stockQuantity,
        @DecimalMin("0.0") BigDecimal additionalPrice
) {
}
