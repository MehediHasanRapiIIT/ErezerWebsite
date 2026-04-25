package com.erezer.dto.request;

import jakarta.validation.constraints.Pattern;

public record UpdateProfileRequest(
        String fullName,

        @Pattern(
                regexp = "^01[3-9]\\d{8}$",
                message = "Phone must be a valid Bangladeshi number (01XXXXXXXXX)"
        )
        String phone,

        String avatarUrl
) {
}
