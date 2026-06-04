package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Student or librarian registration payload")
public record RegisterRequest(
        @Schema(description = "Display name", example = "Jane Student", minLength = 2, maxLength = 120)
        @NotBlank @Size(min = 2, max = 120) String fullName,
        @Schema(description = "Account email address", example = "student@libraryms.local")
        @Email @NotBlank String email,
        @Schema(description = "Account password", example = "student123", minLength = 8, maxLength = 72)
        @Size(min = 8, max = 72) @NotBlank String password
) {
}
