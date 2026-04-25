package com.erezer.dto.response;

import com.erezer.entity.UserStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String avatarUrl,
        UserStatus status,
        Set<String> roles,
        Instant createdAt
) {
}
