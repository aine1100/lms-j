package com.libraryms.controllers;

import com.libraryms.config.OpenApiResponses;
import com.libraryms.dto.auth.AuthResponse;
import com.libraryms.dto.auth.ForgotPasswordRequest;
import com.libraryms.dto.auth.LoginRequest;
import com.libraryms.dto.auth.LogoutRequest;
import com.libraryms.dto.auth.RefreshRequest;
import com.libraryms.dto.auth.RegisterRequest;
import com.libraryms.dto.auth.RegistrationResponse;
import com.libraryms.dto.auth.ResetPasswordRequest;
import com.libraryms.dto.auth.ResendOtpRequest;
import com.libraryms.dto.auth.VerifyOtpRequest;
import com.libraryms.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(
            summary = "Register a student account",
            description = "Creates an inactive student account, generates a 6-digit OTP, and emails it via SMTP. "
                    + "The account must be verified with `/api/auth/verify-otp` before login."
    )
    @ApiResponse(responseCode = "200", description = "Account created; OTP sent",
            content = @Content(schema = @Schema(implementation = RegistrationResponse.class)))
    @OpenApiResponses.StandardPublic
    @PostMapping("/register")
    public RegistrationResponse registerStudent(@Valid @RequestBody RegisterRequest request) {
        return authService.registerStudent(request);
    }

    @Operation(
            summary = "Register a librarian account",
            description = "Creates a librarian account and sends an OTP email. Requires an authenticated librarian JWT."
    )
    @ApiResponse(responseCode = "200", description = "Librarian account created; OTP sent",
            content = @Content(schema = @Schema(implementation = RegistrationResponse.class)))
    @OpenApiResponses.StandardProtected
    @SecurityRequirement(name = OpenApiResponses.BEARER_AUTH)
    @PreAuthorize("hasRole('LIBRARIAN')")
    @PostMapping("/librarians/register")
    public RegistrationResponse registerLibrarian(@Valid @RequestBody RegisterRequest request) {
        return authService.registerLibrarian(request);
    }

    @Operation(
            summary = "Verify email OTP",
            description = "Activates the account when the OTP is correct and not expired. "
                    + "Returns JWT access and refresh tokens."
    )
    @ApiResponse(responseCode = "200", description = "Account activated; tokens issued",
            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @OpenApiResponses.StandardPublic
    @PostMapping("/verify-otp")
    public AuthResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return authService.verifyOtp(request);
    }

    @Operation(
            summary = "Login",
            description = "Authenticates an active account and returns JWT access and refresh tokens."
    )
    @ApiResponse(responseCode = "200", description = "Login successful",
            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @OpenApiResponses.StandardPublic
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(
            summary = "Refresh tokens",
            description = "Accepts a valid refresh token and returns a new access/refresh token pair. "
                    + "The old refresh token is rotated in the database."
    )
    @ApiResponse(responseCode = "200", description = "Tokens refreshed",
            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @OpenApiResponses.StandardPublic
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @Operation(
            summary = "Logout",
            description = "Revokes the supplied refresh token so it can no longer be used."
    )
    @ApiResponse(responseCode = "200", description = "Refresh token revoked")
    @OpenApiResponses.StandardPublic
    @PostMapping("/logout")
    public void logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(new RefreshRequest(request.refreshToken()));
    }

    @Operation(
            summary = "Resend verification OTP",
            description = "Generates and emails a new OTP for an account that has not been verified yet."
    )
    @ApiResponse(responseCode = "200", description = "New OTP sent",
            content = @Content(schema = @Schema(implementation = RegistrationResponse.class)))
    @OpenApiResponses.StandardPublic
    @PostMapping("/resend-otp")
    public RegistrationResponse resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        return authService.resendOtp(request.email());
    }

    @Operation(
            summary = "Request password reset OTP",
            description = "Sends a one-time password reset code to the user's email address."
    )
    @ApiResponse(responseCode = "200", description = "Reset OTP sent",
            content = @Content(schema = @Schema(implementation = RegistrationResponse.class)))
    @OpenApiResponses.StandardPublic
    @PostMapping("/forgot-password")
    public RegistrationResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @Operation(
            summary = "Reset password with OTP",
            description = "Validates the reset OTP and stores the new password."
    )
    @ApiResponse(responseCode = "200", description = "Password updated",
            content = @Content(schema = @Schema(implementation = RegistrationResponse.class)))
    @OpenApiResponses.StandardPublic
    @PostMapping("/reset-password")
    public RegistrationResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
}
