package com.golive.backend.service;

import com.golive.backend.domain.user.User;
import com.golive.backend.dto.request.*;
import com.golive.backend.dto.response.AuthResponse;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.response.UserResponse;
import com.golive.backend.exception.*;
import com.golive.backend.repository.UserRepository;
import com.golive.backend.security.JwtService;
import com.golive.backend.util.TokenGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final AuditService auditService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        String verificationToken = TokenGenerator.generateToken();

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .emailVerificationToken(verificationToken)
                .emailVerificationTokenExpiresAt(LocalDateTime.now().plusHours(24))
                .build();

        user = userRepository.save(user);

        emailService.sendEmailVerification(user.getEmail(), verificationToken);

        auditService.logAction(user.getId(), "USER_REGISTERED");

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getId(),
                user.getRole().name()
        );

        String refreshToken = jwtService.generateRefreshToken(
                user.getUsername(),
                user.getId()
        );

        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiresAt(LocalDateTime.now().plusDays(7));
        userRepository.save(user);

        return AuthResponse.builder()
                .user(UserResponse.fromUser(user))
                .token(token)
                .refreshToken(refreshToken)
                .expiresIn(86400L)
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (user.isAccountLocked()) {
            throw new AccountLockedException(
                    "Account is locked due to multiple failed login attempts. Please try again later."
            );
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.incrementFailedLoginAttempts();
            userRepository.save(user);
            auditService.logAction(user.getId(), "LOGIN_FAILED");
            throw new InvalidCredentialsException("Invalid username or password");
        }

        if (user.getStatus() != com.golive.backend.domain.user.AccountStatus.ACTIVE) {
            throw new AccountSuspendedException("Account is suspended or banned");
        }

        user.resetFailedLoginAttempts();
        user.setLastLoginAt(LocalDateTime.now());

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getId(),
                user.getRole().name()
        );

        String refreshToken = jwtService.generateRefreshToken(
                user.getUsername(),
                user.getId()
        );

        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiresAt(LocalDateTime.now().plusDays(7));
        userRepository.save(user);

        auditService.logAction(user.getId(), "LOGIN_SUCCESS");

        return AuthResponse.builder()
                .user(UserResponse.fromUser(user))
                .token(token)
                .refreshToken(refreshToken)
                .expiresIn(86400L)
                .build();
    }

    @Transactional
    public MessageResponse verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid verification token"));

        if (user.getEmailVerificationTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Verification token has expired");
        }

        user.setEmailVerified(true);
        user.setEmailVerificationToken(null);
        user.setEmailVerificationTokenExpiresAt(null);
        userRepository.save(user);

        auditService.logAction(user.getId(), "EMAIL_VERIFIED");

        return MessageResponse.of("Email verified successfully");
    }

    @Transactional
    public MessageResponse resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getEmailVerified()) {
            throw new RuntimeException("Email is already verified");
        }

        String verificationToken = TokenGenerator.generateToken();
        user.setEmailVerificationToken(verificationToken);
        user.setEmailVerificationTokenExpiresAt(LocalDateTime.now().plusHours(24));
        userRepository.save(user);

        emailService.sendEmailVerification(user.getEmail(), verificationToken);

        return MessageResponse.of("Verification email sent");
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            return MessageResponse.of("If that email exists, a password reset link has been sent");
        }

        String resetToken = TokenGenerator.generateToken();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiresAt(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        emailService.sendPasswordReset(user.getEmail(), user.getUsername(), resetToken);

        auditService.logAction(user.getId(), "PASSWORD_RESET_REQUESTED");

        return MessageResponse.of("If that email exists, a password reset link has been sent");
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByPasswordResetToken(request.getToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid reset token"));

        if (user.getPasswordResetTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Reset token has expired");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiresAt(null);
        user.setRefreshToken(null);
        user.setRefreshTokenExpiresAt(null);
        userRepository.save(user);

        emailService.sendPasswordChanged(user.getEmail(), user.getUsername());

        auditService.logAction(user.getId(), "PASSWORD_RESET_COMPLETED");

        return MessageResponse.of("Password reset successfully");
    }

    @Transactional
    public MessageResponse changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException("New password and confirmation do not match");
        }

        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new PasswordMismatchException("New password must be different from current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setRefreshToken(null);
        user.setRefreshTokenExpiresAt(null);
        userRepository.save(user);

        emailService.sendPasswordChanged(user.getEmail(), user.getUsername());

        auditService.logAction(user.getId(), "PASSWORD_CHANGED");

        return MessageResponse.of("Password changed successfully");
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        try {
            String tokenType = jwtService.extractTokenType(refreshToken);
            if (!"REFRESH".equals(tokenType)) {
                throw new InvalidTokenException("Invalid token type");
            }

            String username = jwtService.extractUsername(refreshToken);

            User user = userRepository.findByRefreshToken(refreshToken)
                    .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

            if (user.getRefreshTokenExpiresAt().isBefore(LocalDateTime.now())) {
                throw new InvalidTokenException("Refresh token has expired");
            }

            if (jwtService.isTokenExpired(refreshToken)) {
                throw new InvalidTokenException("Refresh token has expired");
            }

            String newAccessToken = jwtService.generateToken(
                    user.getUsername(),
                    user.getId(),
                    user.getRole().name()
            );

            String newRefreshToken = jwtService.generateRefreshToken(
                    user.getUsername(),
                    user.getId()
            );

            user.setRefreshToken(newRefreshToken);
            user.setRefreshTokenExpiresAt(LocalDateTime.now().plusDays(7));
            userRepository.save(user);

            return AuthResponse.builder()
                    .user(UserResponse.fromUser(user))
                    .token(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .expiresIn(86400L)
                    .build();

        } catch (Exception e) {
            throw new InvalidTokenException("Invalid refresh token");
        }
    }

    @Transactional
    public MessageResponse logout(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRefreshToken(null);
        user.setRefreshTokenExpiresAt(null);
        userRepository.save(user);

        auditService.logAction(user.getId(), "LOGOUT");

        return MessageResponse.of("Logged out successfully");
    }
}