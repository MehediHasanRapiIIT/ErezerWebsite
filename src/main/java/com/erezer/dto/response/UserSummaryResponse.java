package com.erezer.dto.response;

import com.erezer.entity.UserStatus;

import java.util.Set;
import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String fullName,
        String email,
        Set<String> roles,
        UserStatus status
) {
}
