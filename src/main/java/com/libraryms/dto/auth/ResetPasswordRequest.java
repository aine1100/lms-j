package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Reset password using email OTP")
public record ResetPasswordRequest(
        @Schema(description = "Account email address", example = "student@libraryms.local")
        @Email @NotBlank String email,
        @Schema(description = "6-digit reset OTP from email", example = "123456")
        @Pattern(regexp = "\\d{6}", message = "OTP must be 6 digits") @NotBlank String otp,
        @Schema(description = "New password", example = "newpassword123")
        @Size(min = 8, max = 72) @NotBlank String newPassword
) {
}
