package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Entity.*;
import org.dolvem.insurguard.Repository.MfaLoginChallengeRepository;
import org.dolvem.insurguard.Services.EmailService;
import org.dolvem.insurguard.Services.MfaOtpDeliveryService;
import org.dolvem.insurguard.Services.OtpService;
import org.dolvem.insurguard.Services.SmsService;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static org.dolvem.insurguard.Entity.MfaMethod.AUTHENTICATE_APP;
import static org.dolvem.insurguard.Entity.MfaMethod.PASSKEY;
@Service
public class MfaOtpDeliveryServiceImp  implements MfaOtpDeliveryService {
    private final OtpService otpService;
    private final SmsService smsService;
    private final EmailService emailService;
    private final MfaLoginChallengeRepository challengeRepository;
    public MfaOtpDeliveryServiceImp(OtpService otpService,
                                    SmsService smsService,
                                    EmailService emailService,
                                    MfaLoginChallengeRepository challengeRepository) {
        this.otpService = otpService;
        this.smsService = smsService;
        this.emailService = emailService;
        this.challengeRepository = challengeRepository;
    }

    @Override
    @Transactional
    public void sendOtp(MfaLoginChallenge challenge, CustomerCredential customerCredential) {

        if(challenge == null || customerCredential == null) {
            throw new IllegalArgumentException("MFA login challenge and customer credential  are required");
        }
        Customer customer = challenge.getCustomer();
        MfaCredential mfaCredential = getMfaCredential(challenge, customerCredential, customer);
        String otp = otpService.generateOtp();
        String otpHash = otpService.HashOtp(otp);

        // Store only the hash. Never store the plain OTP.
        challenge.setVerificationCodeHash(otpHash);
        challengeRepository.save(challenge);

        MfaMethod method = mfaCredential.getMethod();

        if (method == null) {
            throw new IllegalStateException(
                    "No MFA delivery method has been configured"
            );
        }

        switch (method) {

            case SMS -> {
                String phoneNumber = customer.getPhoneNumber();

                if (phoneNumber == null || phoneNumber.isBlank()) {
                    throw new IllegalStateException(
                            "Customer phone number is unavailable"
                    );
                }

                smsService.sendMfaOtp(phoneNumber, otp);
            }

            case EMAIL -> {
                String email = customerCredential.getLoginEmail();

                if (email == null || email.isBlank()) {
                    throw new IllegalStateException(
                            "Customer email address is unavailable"
                    );
                }

                emailService.sendMfaOtp(email, otp);
            }

            case AUTHENTICATE_APP, PASSKEY -> throw new IllegalArgumentException(
                    "This MFA method does not use OTP delivery"
            );
        }
    }

    private static @NonNull MfaCredential getMfaCredential(MfaLoginChallenge challenge, CustomerCredential customerCredential, Customer customer) {
        MfaCredential mfaCredential = challenge.getMfaCredential();

        if (customer == null || mfaCredential == null) {
            throw new IllegalArgumentException("MFA challenge information is incomplete"
            );
        }
        if (customerCredential.getCustomer() == null
                || !Objects.equals(
                customer.getCustomerId(),
                customerCredential.getCustomer().getCustomerId()
        )) {
            throw new IllegalArgumentException("Customer credentials do not match the MFA challenge"
            );
        }
        if (!mfaCredential.isEnabled()) {
            throw new IllegalStateException("The selected MFA method is not enabled"
            );
        }
        return mfaCredential;
    }
}
