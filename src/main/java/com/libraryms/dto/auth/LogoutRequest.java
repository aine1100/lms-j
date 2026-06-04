package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Logout and revoke refresh token")
public record LogoutRequest(
        @Schema(
                description = "Refresh token to revoke. Must be a single line with no line breaks.",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        @NotBlank String refreshToken
) {
}
