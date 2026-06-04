package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Email OTP verification payload")
public record VerifyOtpRequest(
        @Schema(description = "Account email address", example = "student@libraryms.local")
        @Email @NotBlank String email,
        @Schema(description = "6-digit OTP from email", example = "123456", pattern = "\\d{6}")
        @NotBlank @Pattern(regexp = "\\d{6}", message = "OTP must be 6 digits") String otp
) {
}
