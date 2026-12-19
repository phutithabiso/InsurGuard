package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.DTOs.Request.PasswordResetConfirmRequest;
import org.dolvem.insurguard.DTOs.Request.PasswordResetRequest;
import org.dolvem.insurguard.DTOs.Response.PasswordResetResponse;
import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Entity.PasswordResetToken;
import org.dolvem.insurguard.Entity.Enums.AccountStatus;
import org.dolvem.insurguard.Entity.Enums.AuditResult;
import org.dolvem.insurguard.Entity.Enums.CredentialStatus;
import org.dolvem.insurguard.Entity.Enums.EventType;
import org.dolvem.insurguard.Repository.CustomerCredentialRepository;
import org.dolvem.insurguard.Repository.PasswordResetTokenRepository;
import org.dolvem.insurguard.Services.EmailService;
import org.dolvem.insurguard.Services.EmailVerificationTokenService;
import org.dolvem.insurguard.Services.LoginAuditService;
import org.dolvem.insurguard.Services.PasswordResetService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class PasswordResetServiceImp implements PasswordResetService {

    private static final Duration TOKEN_VALIDITY =
            Duration.ofMinutes(15);

    private final CustomerCredentialRepository credentialRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailVerificationTokenService tokenService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAuditService loginAuditService;

    @Value("${app.password-reset.url-prefix}")
    private String passwordResetUrlPrefix;

    public PasswordResetServiceImp(
            CustomerCredentialRepository credentialRepository,
            PasswordResetTokenRepository tokenRepository,
            EmailVerificationTokenService tokenService,
            EmailService emailService,
            PasswordEncoder passwordEncoder,
            LoginAuditService loginAuditService
    ) {
        this.credentialRepository = credentialRepository;
        this.tokenRepository = tokenRepository;
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.loginAuditService = loginAuditService;
    }

    @Override
    @Transactional
    public PasswordResetResponse requestPasswordReset(
            PasswordResetRequest request
    ) {
        Instant now = Instant.now();

        String email = request.email().trim();

        CustomerCredential credential =
                credentialRepository.findByLoginEmail(email)
                        .orElse(null);

        // Always return the same response for unknown or ineligible accounts.
        if (credential == null
                || credential.getCredentialStatus() != CredentialStatus.ACTIVE
                || credential.getCustomer() == null
                || credential.getCustomer().getAccountStatus()
                != AccountStatus.ACTIVE) {

            return new PasswordResetResponse(
                    true,
                    now,
                    "If an eligible account exists, password reset instructions will be sent."
            );
        }

        Customer customer = credential.getCustomer();

        // Invalidate any previous reset links for this customer.
        tokenRepository.deleteAllByCustomerCustomerId(
                customer.getCustomerId()
        );

        // Generate a secure token and store only its hash.
        String rawToken = tokenService.generateRawToken();
        String tokenHash = tokenService.hashToken(rawToken);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setCustomer(customer);
        resetToken.setTokenHash(tokenHash);
        resetToken.setExpiresAt(now.plus(TOKEN_VALIDITY));

        tokenRepository.save(resetToken);

        // Send the raw token only to the customer's verified email address.
        String resetUrl = passwordResetUrlPrefix + rawToken;

        emailService.sendPasswordResetLink(
                credential.getLoginEmail(),
                resetUrl
        );

        loginAuditService.record(
                customer,
                EventType.PASSWORD_RESET_REQUESTED,
                AuditResult.SUCCESS,
                null,
                null,
                null
        );

        return new PasswordResetResponse(
                true,
                now,
                "If an eligible account exists, password reset instructions will be sent."
        );
    }

    @Override
    @Transactional
    public PasswordResetResponse confirmPasswordReset(
            PasswordResetConfirmRequest request
    ) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException(
                    "The new password and confirmation do not match."
            );
        }

        String tokenHash = tokenService.hashToken(request.token());

        Instant now = Instant.now();

        // This repository lookup must use PESSIMISTIC_WRITE locking.
        PasswordResetToken resetToken =
                tokenRepository
                        .findByTokenHashAndUsedAtIsNullAndExpiresAtAfter(
                                tokenHash,
                                now
                        )
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Invalid, expired, or already used reset link."
                        ));

        Customer customer = resetToken.getCustomer();

        CustomerCredential credential =
                credentialRepository.findByCustomerCustomerId(
                        customer.getCustomerId()
                ).orElseThrow(() -> new IllegalStateException(
                        "Customer credentials could not be found."
                ));

        if (credential.getCredentialStatus() != CredentialStatus.ACTIVE
                || customer.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new IllegalStateException(
                    "This account is not eligible for password recovery."
            );
        }

        // Encode the new password using the application's Argon2 encoder.
        credential.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );

        credential.setPassword_changed_at(now);
        credential.setPasswordResetRequired(false);

        // Make this reset token unusable.
        resetToken.setUsedAt(now);

        credentialRepository.save(credential);
        tokenRepository.save(resetToken);

        loginAuditService.record(
                customer,
                EventType.PASSWORD_RESET_COMPLETED,
                AuditResult.SUCCESS,
                null,
                null,
                null
        );

        return new PasswordResetResponse(
                true,
                now,
                "Your password has been reset successfully."
        );
    }
}
