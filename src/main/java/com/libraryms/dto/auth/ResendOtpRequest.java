package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Resend OTP to an unverified account")
public record ResendOtpRequest(
        @Schema(description = "Account email address", example = "student@libraryms.local")
        @Email @NotBlank String email
) {
}
