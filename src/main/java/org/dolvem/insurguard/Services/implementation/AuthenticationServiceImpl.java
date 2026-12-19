package org.dolvem.insurguard.Services.implementation;


import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.dolvem.insurguard.DTOs.Request.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.Response.AuthenticationResponse;
import org.dolvem.insurguard.DTOs.Request.CustomerLoginRequest;
import org.dolvem.insurguard.DTOs.Request.MfaMethodSelectionRequest;
import org.dolvem.insurguard.DTOs.Response.CustomerResponse;
import org.dolvem.insurguard.DTOs.Response.MfaMethodOptionResponse;
import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Entity.Enums.AuditResult;
import org.dolvem.insurguard.Entity.Enums.EventType;
import org.dolvem.insurguard.Entity.Enums.MfaMethod;
import org.dolvem.insurguard.Entity.MfaCredential;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;
import org.dolvem.insurguard.Repository.CustomerCredentialRepository;
import org.dolvem.insurguard.Repository.CustomerRepository;
import org.dolvem.insurguard.Repository.MfaCredentialRepository;
import org.dolvem.insurguard.Services.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service

public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository;

    private final CustomerCredentialRepository credentialRepository;
    private  final CustomerRepository customerRepository;
    private final MfaCredentialRepository mfaCredentialRepository;

    private final PendingAuthenticationSessionService pendingSessionService;
    private final MfaLoginChallengeService mfaLoginChallengeService;
    private final MfaOtpDeliveryService otpDeliveryService;
    private final MfaVerificationService mfaVerificationService;
    private final LoginAuditService loginAuditService;


    public AuthenticationServiceImpl(AuthenticationManager authenticationManager,
                                     UserDetailsService userDetailsService,
                                     SecurityContextRepository securityContextRepository,
                                     CustomerCredentialRepository credentialRepository,
                                     CustomerRepository customerRepository,
                                     MfaCredentialRepository mfaCredentialRepository,
                                     PendingAuthenticationSessionService pendingSessionService,
                                     MfaLoginChallengeService mfaLoginChallengeService,
                                     MfaOtpDeliveryService otpDeliveryService,
                                     MfaVerificationService mfaVerificationService,
                                     LoginAuditService loginAuditService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.securityContextRepository = securityContextRepository;
        this.credentialRepository = credentialRepository;
        this.customerRepository = customerRepository;
        this.mfaCredentialRepository = mfaCredentialRepository;
        this.pendingSessionService = pendingSessionService;
        this.mfaLoginChallengeService = mfaLoginChallengeService;
        this.otpDeliveryService = otpDeliveryService;
        this.mfaVerificationService = mfaVerificationService;
        this.loginAuditService = loginAuditService;
    }


    @Override
    @Transactional
    public AuthenticationResponse login(
            CustomerLoginRequest request,
            HttpServletRequest serverRequest,
            HttpServletResponse serverResponse
    ){
        if (request == null || serverRequest == null || serverResponse == null) {
            throw new IllegalArgumentException("Login request information is required");
        }
        String email = normalizeEmail(request.email());

       SecurityContextHolder.clearContext();

        HttpSession existingSession = serverRequest.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate();
        }
        CustomerCredential credential = credentialRepository
                .findByLoginEmail(email).orElse(null);

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            email,
                            request.password()
                    )
            );
        } catch (AuthenticationException e) {
            recordAudit(credential == null ? null : credential.getCustomer(),
                    EventType.LOGIN_FAILURE,
                    AuditResult.DENIED,
                    serverRequest);
            throw e;
        }
        if (credential == null || credential.getCustomer() == null){
            throw new IllegalArgumentException(" Authenticated customer information is unavailable");
        }
        Customer customer = credential.getCustomer();

        pendingSessionService.clear(serverRequest);


        List<MfaCredential> enabledCredentials =
                mfaCredentialRepository.findAllByCustomerCustomerIdAndEnabledTrue(
                        customer.getCustomerId()
                );

        boolean hasInvalidConfiguration = enabledCredentials.stream()
                .anyMatch(method -> method.getMethod() == null);

        if (hasInvalidConfiguration) {
            throw new IllegalStateException(
                    "Your MFA configuration is incomplete. Please contact support."
            );
        }

        List<MfaCredential> supportedMethods = enabledCredentials.stream()
                .filter(method -> method.getMethod() != MfaMethod.PASSKEY)
                .toList();

        if (!enabledCredentials.isEmpty() && supportedMethods.isEmpty()) {
            throw new IllegalStateException(
                    "Your configured MFA method is not currently supported. Please contact support."
            );
        }

        if (!supportedMethods.isEmpty()) {
            pendingSessionService.create(
                    serverRequest,
                    customer.getCustomerId()
            );

            List<MfaMethodOptionResponse> options = supportedMethods.stream()
                    .map(method -> toMfaOption(method, credential))
                    .toList();

            return new AuthenticationResponse(
                    false,
                    true,
                    "Password accepted. Select an MFA method to continue",
                    null,
                    null,
                    options
            );
        }
    establishAuthenticatedSession(
            authentication,
            serverRequest,
            serverResponse
            );

        credential.setLast_successful_login_at(Instant.now());

    recordAudit(
            customer,
            EventType.LOGIN_SUCCESS,
            AuditResult.SUCCESS,
            serverRequest
            );

        return authenticatedResponse(customer);
}



    @Override
    @Transactional
    public AuthenticationResponse completeMfaLogin(MfaVerificationRequest request, HttpServletRequest serverRequest, HttpServletResponse serverResponse) {
        if (request == null || request.challengeId() == null) {
            throw new IllegalArgumentException("MFA Verification information is required");
        }
        PendingAuthentication pending = pendingSessionService.getValid(serverRequest);

        if (pending == null || pending.challengeId() == null) {
            throw new IllegalArgumentException("No active MFA challenge was found");

        }
        UUID submittedChallengeId;
        try {
            submittedChallengeId = UUID.fromString(request.challengeId());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid MFA challenge ID");
        }
        if (!pending.challengeId().equals(submittedChallengeId)) {
            throw new IllegalArgumentException("MFA challenge does not match this login session");

        }
        var verification = mfaVerificationService.verifyLoginCode(request);
        if (!verification.verified()) {
            Customer customer = customerRepository
                    .findById(pending.customerId())
                    .orElse(null);

            recordAudit(customer,
                    EventType.MFA_FAILURE,
                    AuditResult.DENIED,
                    serverRequest);

        throw new IllegalArgumentException(verification.message());
    }
    Customer customer = customerRepository
            .findById(pending.customerId())
            .orElseThrow(() -> new EntityNotFoundException("Customer account was not found"));

        CustomerCredential credential = credentialRepository
                .findByCustomerCustomerId(customer.getCustomerId())
                .orElseThrow(()-> new EntityNotFoundException("Customer login credentials were not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(credential.getLoginEmail());

        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        establishAuthenticatedSession(
                authentication,
                serverRequest,
                serverResponse
                );
        credential.setLast_successful_login_at(Instant.now());

        recordAudit( customer,
                EventType.MFA_SUCCESS,
                AuditResult.SUCCESS,
                serverRequest);
        recordAudit(
                customer,
                EventType.LOGIN_SUCCESS,
                AuditResult.SUCCESS,serverRequest
        );

        pendingSessionService.clear(serverRequest);

        return authenticatedResponse(customer);

    }

    @Override
    @Transactional
    public void logout(HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null) {

            credentialRepository.findByLoginEmail(normalizeEmail(authentication.getName()))
                    .ifPresent(credential -> {
                        recordAudit(
                                credential.getCustomer(),
                                EventType.LOGOUT,
                                AuditResult.SUCCESS,
                                servletRequest
                        );

                        if (credential.getCustomer() != null) {
                            pendingSessionService.clear(
                                    servletRequest,
                                    credential.getCustomer().getCustomerId()
                            );
                        }
                    });
        }

        // Clear any remaining pending MFA session
        pendingSessionService.clear(servletRequest);

        SecurityContextHolder.clearContext();

        securityContextRepository.saveContext(
                SecurityContextHolder.createEmptyContext(),
                servletRequest,
                servletResponse
        );

        HttpSession session = servletRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @Override
    @Transactional
    public AuthenticationResponse selectMfaMethod(
            MfaMethodSelectionRequest request,
            HttpServletRequest serverRequest,
            HttpServletResponse serverResponse
    ) {
        if (request == null || request.mfaId() == null) {
            throw new IllegalArgumentException("An MFA Credential ID is required");
        }

        PendingAuthentication pending = pendingSessionService.getValid(serverRequest);
        if (pending == null) {
            throw new IllegalArgumentException("Your login session has expired. Please log in again");
        }

        if (pending.challengeId() != null) {
            throw new IllegalStateException("An MFA challenge has already been selected");
        }

        Customer customer = customerRepository
                .findById(pending.customerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer account was not found"));

        MfaCredential mfaCredential = mfaCredentialRepository
                .findByMfaIdAndCustomerCustomerId(request.mfaId(), customer.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("The selected MFA method is unavailable"));

        if (!mfaCredential.isEnabled()
                || mfaCredential.getMethod() == null
                || mfaCredential.getMethod() == MfaMethod.PASSKEY) {
            throw new IllegalArgumentException("The selected MFA method is not supported");
        }


        MfaLoginChallenge challenge =
                mfaLoginChallengeService.createMfaLoginChallenge(
                      // null,
                        customer,
                        mfaCredential
                );
        pendingSessionService.attachChallenge(serverRequest, challenge.getChallengeId());

        if (mfaCredential.getMethod() == MfaMethod.EMAIL
                || mfaCredential.getMethod() == MfaMethod.SMS) {

            CustomerCredential customerCredential = credentialRepository
                    .findByCustomerCustomerId(customer.getCustomerId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Customer login credentials were not found"));

            otpDeliveryService.sendOtp(challenge, customerCredential);
        }

        CustomerCredential credential = credentialRepository
                .findByCustomerCustomerId(customer.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Customer login credentials were not found"));

        return new AuthenticationResponse(
                false,
                true,
                "MFA challenge created. Complete verification to sign in.",
                null,
                challenge.getChallengeId(),
                List.of(toMfaOption(mfaCredential, credential))
        );
    }

    // normalize email
    private String normalizeEmail( String email) {
        if(email == null || email.isBlank()){
            throw  new IllegalArgumentException("Email address is required");
        }
        return  email.trim().toLowerCase(Locale.ROOT);
    }


    private void recordAudit(Customer customer, EventType eventType, AuditResult result, HttpServletRequest request) {
        String sourceIp = request.getRemoteAddr();
        String deviceInformation = request.getHeader("User-Agent");

        loginAuditService.record(
                customer,
                eventType,
                result,
                sourceIp,
                deviceInformation,
                UUID.randomUUID().toString()
        );
    }
    private MfaMethodOptionResponse toMfaOption(MfaCredential credential, CustomerCredential customerCredential) {
        String destination = switch (credential.getMethod()){
            case EMAIL -> maskEmail( customerCredential.getLoginEmail());
            case SMS -> maskPhone(credential.getCustomer().getPhoneNumber());
            case AUTHENTICATE_APP -> "Authenticator app";
            case PASSKEY -> "Unsupported";
        };
        return new MfaMethodOptionResponse(
                credential.getMfaId(),
                credential.getMethod(),
                destination
        );
    }

    private String maskPhone(String phone) {
        if(phone == null || phone.length()< 4){
            return  "Phone number";
        }
        return "********" + phone.substring(phone.length()- 4);
    }

    private String maskEmail(String email) {
        if(email == null || !email.contains("@")){
            return " Email address";
        }
        int at = email.indexOf("@");
        String name = email.substring(0,at);

        String visible = name.length() <= 2
                ?name.substring(0,1)
                : name.substring(0,2);
        return visible + "***" + email.substring(at);
    }
    private void establishAuthenticatedSession(
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        request.getSession(true);
        request.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(
                context,
                request,
                response
        );
    }
    private AuthenticationResponse authenticatedResponse(Customer customer) {

        CustomerCredential credential = credentialRepository
                .findByCustomerCustomerId(customer.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Customer login credentials were not found"
                ));

        return new AuthenticationResponse(
                true,
                false,
                "Authentication successful",
                new CustomerResponse(
                        customer.getCustomerId(),
                        customer.getFullName(),
                        customer.getDateOfBirth(),
                        customer.getGender(),
                        credential.getLoginEmail(),
                        customer.getPhoneNumber(),
                        customer.getAlternativePhone(),
                        customer.getStreetAddress(),
                        customer.getSuburb(),
                        customer.getCity(),
                        customer.getProvince(),
                        customer.getPostalCode(),
                        customer.getCountry(),
                        customer.getAccountStatus(),
                        customer.getCreated_at(),
                        customer.getUpdated_at()
                ),
                null,
                List.of()
        );
    }

}
