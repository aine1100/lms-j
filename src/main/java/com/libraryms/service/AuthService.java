package com.libraryms.service;

import com.libraryms.enums.NotificationType;
import com.libraryms.enums.Role;
import com.libraryms.dto.auth.AccountResponse;
import com.libraryms.dto.auth.AuthResponse;
import com.libraryms.dto.auth.ChangePasswordRequest;
import com.libraryms.dto.auth.ForgotPasswordRequest;
import com.libraryms.dto.auth.LoginRequest;
import com.libraryms.dto.auth.RefreshRequest;
import com.libraryms.dto.auth.RegisterRequest;
import com.libraryms.dto.auth.RegistrationResponse;
import com.libraryms.dto.auth.ResetPasswordRequest;
import com.libraryms.dto.auth.UpdateAccountRequest;
import com.libraryms.dto.auth.VerifyOtpRequest;
import com.libraryms.exceptions.NotFoundException;
import com.libraryms.models.LibraryUser;
import com.libraryms.security.JwtService;
import com.libraryms.repository.UserRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final NotificationService notificationService;
    private final long accessTokenTtlMinutes;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService,
                       EmailService emailService,
                       NotificationService notificationService,
                       @Value("${app.jwt.access-token-ttl-minutes:15}") long accessTokenTtlMinutes) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.emailService = emailService;
        this.notificationService = notificationService;
        this.accessTokenTtlMinutes = accessTokenTtlMinutes;
    }

    public RegistrationResponse registerStudent(RegisterRequest request) {
        return register(request, Role.STUDENT);
    }

    public RegistrationResponse registerLibrarian(RegisterRequest request) {
        return register(request, Role.LIBRARIAN);
    }

    public RegistrationResponse register(RegisterRequest request, Role role) {
        String email = request.email().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("An account already exists for that email");
        }

        String otp = generateOtp();
        LibraryUser user = new LibraryUser(
                request.fullName(),
                email,
                passwordEncoder.encode(request.password()),
                role,
                false,
                false
        );
        user.setVerificationCodeHash(passwordEncoder.encode(otp));
        user.setVerificationCodeExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));

        LibraryUser saved = userRepository.save(user);
        emailService.sendVerificationOtp(saved, otp);
        notificationService.create(
                saved,
                "Verify your account",
                "We sent a one-time passcode to your email address. Use it to activate your account.",
                NotificationType.OTP
        );
        return new RegistrationResponse("Account created. Check your email for the OTP verification code.", AccountResponse.from(saved));
    }

    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        LibraryUser user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new IllegalStateException("No account found for that email"));

        if (user.isEmailVerified()) {
            return issueTokens(user);
        }
        if (user.getVerificationCodeHash() == null || user.getVerificationCodeExpiresAt() == null) {
            throw new IllegalStateException("Verification code expired. Please request a new OTP");
        }
        if (user.getVerificationCodeExpiresAt().isBefore(Instant.now())) {
            throw new IllegalStateException("Verification code expired. Please request a new OTP");
        }
        if (!passwordEncoder.matches(request.otp(), user.getVerificationCodeHash())) {
            throw new IllegalStateException("Invalid OTP");
        }

        user.setEnabled(true);
        user.setEmailVerified(true);
        user.clearVerificationCode();
        LibraryUser saved = userRepository.save(user);
        emailService.sendAccountActivated(saved);
        notificationService.create(
                saved,
                "Account activated",
                "Your account is active. You can now sign in and borrow books.",
                NotificationType.ACCOUNT_ACTIVATED
        );
        return issueTokens(saved);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );
        LibraryUser user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new NotFoundException("Account not found"));
        return issueTokens(user);
    }

    public AuthResponse refresh(RefreshRequest request) {
        String refreshToken = request.refreshToken();
        if (!jwtService.isTokenValid(refreshToken, "refresh")) {
            throw new IllegalStateException("Invalid refresh token");
        }

        var storedToken = refreshTokenService.findActive(refreshToken)
                .orElseThrow(() -> new IllegalStateException("Refresh token revoked or expired"));
        LibraryUser user = storedToken.getUser();
        refreshTokenService.revoke(refreshToken);
        return issueTokens(user);
    }

    public void logout(RefreshRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    public RegistrationResponse resendOtp(String email) {
        LibraryUser user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new NotFoundException("Account not found"));
        if (user.isEmailVerified()) {
            throw new IllegalStateException("Account is already verified");
        }
        String otp = generateOtp();
        user.setVerificationCodeHash(passwordEncoder.encode(otp));
        user.setVerificationCodeExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));
        LibraryUser saved = userRepository.save(user);
        emailService.sendVerificationOtp(saved, otp);
        notificationService.create(
                saved,
                "OTP resent",
                "A new verification OTP has been sent to your email address.",
                NotificationType.OTP
        );
        return new RegistrationResponse("A new OTP has been sent to your email.", AccountResponse.from(saved));
    }

    public AccountResponse currentAccount(String email) {
        return AccountResponse.from(userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new NotFoundException("Account not found")));
    }

    public AccountResponse updateAccount(String currentEmail, UpdateAccountRequest request) {
        LibraryUser user = userRepository.findByEmail(currentEmail.toLowerCase())
                .orElseThrow(() -> new NotFoundException("Account not found"));

        String requestedEmail = request.email().toLowerCase();
        if (!user.getEmail().equals(requestedEmail) && userRepository.existsByEmail(requestedEmail)) {
            throw new IllegalStateException("That email is already in use");
        }

        boolean emailChanged = !user.getEmail().equals(requestedEmail);
        user.setFullName(request.fullName());
        user.setEmail(requestedEmail);

        if (emailChanged) {
            refreshTokenService.revokeAllActiveTokens(user);
            user.setEnabled(false);
            user.setEmailVerified(false);
            String otp = generateOtp();
            user.setVerificationCodeHash(passwordEncoder.encode(otp));
            user.setVerificationCodeExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));
            LibraryUser saved = userRepository.save(user);
            emailService.sendVerificationOtp(saved, otp);
            notificationService.create(
                    saved,
                    "Verify new email",
                    "Your email address changed. We sent a new OTP to activate the updated account.",
                    NotificationType.OTP
            );
            return AccountResponse.from(saved);
        }

        return AccountResponse.from(userRepository.save(user));
    }

    public AccountResponse changePassword(String currentEmail, ChangePasswordRequest request) {
        LibraryUser user = userRepository.findByEmail(currentEmail.toLowerCase())
                .orElseThrow(() -> new NotFoundException("Account not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalStateException("Current password is incorrect");
        }
        refreshTokenService.revokeAllActiveTokens(user);
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        return AccountResponse.from(userRepository.save(user));
    }

    public RegistrationResponse forgotPassword(ForgotPasswordRequest request) {
        LibraryUser user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new NotFoundException("Account not found"));
        String otp = generateOtp();
        user.setPasswordResetCodeHash(passwordEncoder.encode(otp));
        user.setPasswordResetCodeExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));
        userRepository.save(user);
        emailService.sendPasswordResetOtp(user, otp);
        notificationService.create(
                user,
                "Password reset code",
                "A password reset OTP has been sent to your email address.",
                NotificationType.OTP
        );
        return new RegistrationResponse("Password reset code sent to your email.", AccountResponse.from(user));
    }

    public RegistrationResponse resetPassword(ResetPasswordRequest request) {
        LibraryUser user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new NotFoundException("Account not found"));
        if (user.getPasswordResetCodeHash() == null || user.getPasswordResetCodeExpiresAt() == null) {
            throw new IllegalStateException("Password reset code expired. Please request a new one");
        }
        if (user.getPasswordResetCodeExpiresAt().isBefore(Instant.now())) {
            throw new IllegalStateException("Password reset code expired. Please request a new one");
        }
        if (!passwordEncoder.matches(request.otp(), user.getPasswordResetCodeHash())) {
            throw new IllegalStateException("Invalid OTP");
        }
        refreshTokenService.revokeAllActiveTokens(user);
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.clearPasswordResetCode();
        userRepository.save(user);
        return new RegistrationResponse("Password updated successfully.", AccountResponse.from(user));
    }

    private AuthResponse issueTokens(LibraryUser user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        refreshTokenService.save(refreshToken, user, jwtService.getExpiration(refreshToken));
        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                accessTokenTtlMinutes * 60,
                AccountResponse.from(user)
        );
    }

    private String generateOtp() {
        int otp = ThreadLocalRandom.current().nextInt(100000, 1_000_000);
        return String.valueOf(otp);
    }
}
