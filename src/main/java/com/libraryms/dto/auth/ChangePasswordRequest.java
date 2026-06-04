package com.libraryms.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Change password for the authenticated user")
public record ChangePasswordRequest(
        @Schema(description = "Current password", example = "student123")
        @NotBlank String currentPassword,
        @Schema(description = "New password", example = "newpassword123")
        @Size(min = 8, max = 72) @NotBlank String newPassword
) {
}
