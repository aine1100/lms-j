package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Update profile name and email")
public record UpdateAccountRequest(
        @Schema(description = "Display name", example = "Jane Student")
        @NotBlank @Size(min = 2, max = 120) String fullName,
        @Schema(description = "Email address", example = "student@libraryms.local")
        @Email @NotBlank String email
) {
}
