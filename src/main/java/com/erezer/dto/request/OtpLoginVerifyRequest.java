package com.erezer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OtpLoginVerifyRequest(
        @NotBlank
        @Pattern(regexp = "^01[3-9]\\d{8}$", message = "Invalid Bangladeshi phone number")
        String phone,

        @NotBlank String otp
) {
}
