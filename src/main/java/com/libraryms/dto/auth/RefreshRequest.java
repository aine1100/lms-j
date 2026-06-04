package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Refresh token rotation request")
public record RefreshRequest(
        @Schema(
                description = "Valid refresh token from login or verify-otp. Must be a single line with no line breaks.",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        @NotBlank String refreshToken
) {
}
