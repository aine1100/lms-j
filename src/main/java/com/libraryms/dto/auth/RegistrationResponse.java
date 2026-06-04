package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registration or OTP workflow response")
public record RegistrationResponse(
        @Schema(description = "Human-readable status message", example = "Account created. Check your email for the OTP verification code.")
        String message,
        @Schema(description = "Account snapshot")
        AccountResponse account
) {
}
