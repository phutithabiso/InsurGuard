package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Entity.EmailVerificationToken;
import org.dolvem.insurguard.Entity.Enums.AccountStatus;
import org.dolvem.insurguard.Entity.Enums.CredentialStatus;
import org.dolvem.insurguard.Repository.EmailVerificationTokenRepository;
import org.dolvem.insurguard.Services.EmailService;
import org.dolvem.insurguard.Services.EmailVerificationService;
import org.dolvem.insurguard.Services.EmailVerificationTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class EmailVerificationServiceImpl
        implements EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailVerificationTokenService tokenService;
    private final EmailService emailService;

    @Value("${app.verification.url-prefix}")
    private String verificationUrlPrefix;

    public EmailVerificationServiceImpl(
            EmailVerificationTokenRepository tokenRepository,
            EmailVerificationTokenService tokenService,
            EmailService emailService) {

        this.tokenRepository = tokenRepository;
        this.tokenService = tokenService;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public void sendVerificationEmail(
            CustomerCredential customerCredential) {

        if (customerCredential == null) {
            throw new IllegalArgumentException(
                    "Customer credentials are required"
            );
        }

        if (customerCredential.getCustomer() == null) {
            throw new IllegalArgumentException(
                    "Customer account is required"
            );
        }

        if (customerCredential.getCredentialStatus()
                != CredentialStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException(
                    "This account does not require email verification"
            );
        }

        // Remove any previous verification tokens for this credential.
        tokenRepository.deleteAllByCustomerCredential(customerCredential);

        // Generate a new raw token and hash it before database storage.
        String rawToken = tokenService.generateRawToken();
        String tokenHash = tokenService.hashToken(rawToken);

        Instant now = Instant.now();

        EmailVerificationToken verificationToken =
                new EmailVerificationToken();

        verificationToken.setCustomerCredential(customerCredential);
        verificationToken.setTokenHash(tokenHash);
        verificationToken.setExpiresAt(
                now.plus(Duration.ofHours(24))
        );

        tokenRepository.save(verificationToken);

        // The raw token is sent by email; it is never stored in the database.
        String verificationUrl = verificationUrlPrefix + rawToken;

        emailService.sendEmailVerificationLink(
                customerCredential.getLoginEmail(),
                verificationUrl
        );
    }

    @Override
    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Verification token is required"
            );
        }

        String tokenHash = tokenService.hashToken(rawToken);

        EmailVerificationToken verificationToken =
                tokenRepository.findByTokenHashForUpdate(tokenHash)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Invalid or expired verification link"
                        ));

        Instant now = Instant.now();

        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "This verification link has already been used"
            );
        }

        if (!verificationToken.getExpiresAt().isAfter(now)) {
            throw new IllegalArgumentException(
                    "Invalid or expired verification link"
            );
        }

        CustomerCredential credential =
                verificationToken.getCustomerCredential();

        Customer customer = credential.getCustomer();

        if (credential.getCredentialStatus()
                != CredentialStatus.PENDING_VERIFICATION
                || customer.getAccountStatus() != AccountStatus.PENDING) {

            throw new IllegalStateException(
                    "This account cannot be activated"
            );
        }

        // Mark the email as verified and activate the account.
        credential.setEmail_verified_at(now);
        credential.setCredentialStatus(CredentialStatus.ACTIVE);
        customer.setAccountStatus(AccountStatus.ACTIVE);

        // Make the token unusable after successful verification.
        verificationToken.setUsedAt(now);

        tokenRepository.save(verificationToken);
    }
}