package com.libraryms.dto.auth;

import com.libraryms.enums.Role;
import com.libraryms.models.LibraryUser;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User account profile")
public record AccountResponse(
        @Schema(description = "User ID", example = "1")
        Long id,
        @Schema(description = "Display name", example = "Jane Student")
        String fullName,
        @Schema(description = "Email address", example = "student@libraryms.local")
        String email,
        @Schema(description = "Application role", example = "STUDENT")
        Role role,
        @Schema(description = "Whether the account can log in", example = "true")
        boolean enabled,
        @Schema(description = "Whether the email address has been verified", example = "true")
        boolean emailVerified
) {
    public static AccountResponse from(LibraryUser user) {
        return new AccountResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.isEmailVerified()
        );
    }
}
