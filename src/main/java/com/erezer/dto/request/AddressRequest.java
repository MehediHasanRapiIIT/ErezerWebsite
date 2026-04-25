package com.erezer.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        String label,

        @NotBlank(message = "Address line 1 is required")
        String addressLine1,

        String addressLine2,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "District is required")
        String district,

        String postalCode
) {
}
