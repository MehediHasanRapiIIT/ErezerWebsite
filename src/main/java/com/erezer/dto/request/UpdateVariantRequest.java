package com.erezer.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateVariantRequest(
        @Size(max = 20) String size,
        @Size(max = 50) String color,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String colorHex,
        @DecimalMin("0.0") BigDecimal additionalPrice,
        Boolean isActive
) {
}
