package com.erezer.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
        @NotBlank(message = "Full name is required")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @Pattern(
                regexp = "^01[3-9]\\d{8}$",
                message = "Phone must be a valid Bangladeshi number (01XXXXXXXXX)"
        )
        String phone,

        @NotBlank(message = "Password is required")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()\\-_=+\\[\\]{};:'\",.<>?/\\\\|`~]).{8,}$",
                message = "Password must be at least 8 characters with 1 uppercase, 1 digit, and 1 special character"
        )
        String password
) {
}
