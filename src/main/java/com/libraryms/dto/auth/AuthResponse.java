package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT token pair returned after login or OTP verification")
public record AuthResponse(
        @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,
        @Schema(description = "JWT refresh token stored server-side for rotation/revocation")
        String refreshToken,
        @Schema(description = "Token type", example = "Bearer")
        String tokenType,
        @Schema(description = "Access token lifetime in seconds", example = "900")
        long expiresInSeconds,
        @Schema(description = "Authenticated account profile")
        AccountResponse account
) {
}
