package com.erezer.dto.response;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserSummaryResponse user
) {
    public static AuthResponse of(String accessToken, long expiresInMs, UserSummaryResponse user) {
        return new AuthResponse(accessToken, "Bearer", expiresInMs / 1000, user);
    }
}
