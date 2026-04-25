package com.erezer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangePasswordRequest(
        @NotBlank(message = "Current password is required")
        String currentPassword,

        @NotBlank
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()\\-_=+\\[\\]{};:'\",.<>?/\\\\|`~]).{8,}$",
                message = "Password must be at least 8 characters with 1 uppercase, 1 digit, and 1 special character"
        )
        String newPassword
) {
}
