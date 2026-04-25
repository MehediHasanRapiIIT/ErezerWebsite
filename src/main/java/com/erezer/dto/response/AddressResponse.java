package com.erezer.dto.response;

import java.util.UUID;

public record AddressResponse(
        UUID id,
        String label,
        String addressLine1,
        String addressLine2,
        String city,
        String district,
        String postalCode,
        boolean isDefault
) {
}
