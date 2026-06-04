package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Login credentials")
public record LoginRequest(
        @Schema(description = "Account email address", example = "student@libraryms.local")
        @Email @NotBlank String email,
        @Schema(description = "Account password", example = "student123")
        @Size(min = 8, max = 72) @NotBlank String password
) {
}
