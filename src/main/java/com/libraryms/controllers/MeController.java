package com.libraryms.controllers;

import com.libraryms.config.OpenApiResponses;
import com.libraryms.dto.auth.AccountResponse;
import com.libraryms.dto.auth.ChangePasswordRequest;
import com.libraryms.dto.auth.UpdateAccountRequest;
import com.libraryms.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Account")
@SecurityRequirement(name = OpenApiResponses.BEARER_AUTH)
public class MeController {

    private final AuthService authService;

    public MeController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Get current account", description = "Returns the authenticated user's profile.")
    @ApiResponse(responseCode = "200", description = "Current account",
            content = @Content(schema = @Schema(implementation = AccountResponse.class)))
    @OpenApiResponses.StandardProtected
    @GetMapping("/me")
    public AccountResponse me(Principal principal) {
        return authService.currentAccount(principal.getName());
    }

    @Operation(
            summary = "Update current account",
            description = "Updates the user's full name and email. "
                    + "If the email changes, the account is disabled until the new address is verified with a fresh OTP."
    )
    @ApiResponse(responseCode = "200", description = "Account updated",
            content = @Content(schema = @Schema(implementation = AccountResponse.class)))
    @OpenApiResponses.StandardProtected
    @PutMapping("/me")
    public AccountResponse updateMe(Principal principal, @Valid @RequestBody UpdateAccountRequest request) {
        return authService.updateAccount(principal.getName(), request);
    }

    @Operation(
            summary = "Change password",
            description = "Changes the password after validating the current password."
    )
    @ApiResponse(responseCode = "200", description = "Password changed",
            content = @Content(schema = @Schema(implementation = AccountResponse.class)))
    @OpenApiResponses.StandardProtected
    @PutMapping("/me/password")
    public AccountResponse changePassword(Principal principal, @Valid @RequestBody ChangePasswordRequest request) {
        return authService.changePassword(principal.getName(), request);
    }
}
