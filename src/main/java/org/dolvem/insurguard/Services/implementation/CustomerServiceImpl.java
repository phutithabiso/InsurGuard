package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.DTOs.Request.CustomerProfileUpdateRequest;
import org.dolvem.insurguard.DTOs.Request.CustomerRegistrationRequest;
import org.dolvem.insurguard.DTOs.Response.CustomerResponse;
import org.dolvem.insurguard.Entity.*;
import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.CustomerRole;
import org.dolvem.insurguard.Entity.Enums.AccountStatus;
import org.dolvem.insurguard.Entity.Enums.CredentialStatus;
import org.dolvem.insurguard.Entity.Enums.RoleName;
import org.dolvem.insurguard.Repository.CustomerCredentialRepository;
import org.dolvem.insurguard.Repository.CustomerRepository;
import org.dolvem.insurguard.Repository.CustomerRoleRepository;
import org.dolvem.insurguard.Services.CustomerService;
import org.dolvem.insurguard.Services.EmailVerificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import static org.apache.logging.log4j.util.Strings.trimToNull;

@Service
public class CustomerServiceImpl implements CustomerService {

    private  final CustomerRepository customerRepository;
    private final CustomerCredentialRepository credentialRepository;
    private final CustomerRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerCredentialRepository credentialRepository,
                               CustomerRoleRepository roleRepository,
                               PasswordEncoder passwordEncoder, EmailVerificationService emailVerificationService) {
        this.customerRepository = customerRepository;
        this.credentialRepository = credentialRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
    }

    @Override
    @Transactional
    public CustomerResponse registerCustomer(CustomerRegistrationRequest request) {
        String normalizeEmail = request.email().trim()
                .toLowerCase(Locale.ROOT);
        // we are checking if an email already exits
        if(credentialRepository.existsByLoginEmail(normalizeEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }
        Instant now = Instant.now();
        // now we are creating a profile
        Customer customer = new Customer();

        customer.setFullName(request.fullName().trim());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setGender(trimToNull(request.gender()));


        customer.setPhoneNumber(request.phoneNumber() == null
                ? null : request.phoneNumber().trim());
        customer.setAlternativePhone(trimToNull(request.alternativePhone()));

        customer.setStreetAddress(trimToNull(request.streetAddress()));
        customer.setSuburb(trimToNull(request.suburb()));
        customer.setCity(trimToNull(request.city()));
        customer.setProvince(trimToNull(request.province()));
        customer.setPostalCode(trimToNull(request.postalCode()));
        customer.setCountry(trimToNull(request.country()));


        customer.setAccountStatus(AccountStatus.PENDING);
        customer.setCreated_at(now);
        customer.setUpdated_at(now);

        Customer savedCustomer = customerRepository.save(customer);

        //2. creating customer credential
        CustomerCredential credential = new CustomerCredential();

        credential.setCustomer(savedCustomer);
        credential.setLoginEmail(normalizeEmail);

        // we have to hash the password
        credential.setPasswordHash(passwordEncoder.encode(request.password()));
        credential.setCredentialStatus(CredentialStatus.PENDING_VERIFICATION);
        credential.setCreated_at(now);
        credential.setPasswordResetRequired(false);
        credential.setCreated_at(now);
        credential.setUpdated_at(now);

        //save credential
        CustomerCredential savedCredential = credentialRepository.save(credential);

        //3. Now we assign the default CUSTOMER role
        CustomerRole customerRole = new CustomerRole();
        customerRole.setCustomer(savedCustomer);
        customerRole.setRoleName(RoleName.CUSTOMER);
        roleRepository.save(customerRole);
        // Send the customer an email verification link.
        emailVerificationService.sendVerificationEmail(savedCredential);

        return toCustomerResponse(savedCustomer,savedCredential);
    }



    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerProfile(UUID customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));
        CustomerCredential credential = credentialRepository.findByCustomerCustomerId(customerId)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Credential not found"));
        return toCustomerResponse(customer,credential);
    }

    @Override
    @Transactional
    public CustomerResponse updateCustomerProfile(UUID customerId, CustomerProfileUpdateRequest request) {

        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));

        CustomerCredential credential =
                credentialRepository.findByCustomerCustomerId(customerId).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Credential not found"));

        if (request.fullName() != null) {
            if (request.fullName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Full name cannot be blank");
            }
            customer.setFullName(request.fullName().trim());
        }

        if (request.dateOfBirth() != null) {
            customer.setDateOfBirth(request.dateOfBirth());
        }

        if (request.gender() != null) {
            customer.setGender(trimToNull(request.gender()));
        }

        if (request.phoneNumber() != null) {
            if (request.phoneNumber().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Phone number cannot be blank");
            }
            customer.setPhoneNumber(request.phoneNumber().trim());
        }

        if (request.alternativePhone() != null) {
            customer.setAlternativePhone(trimToNull(request.alternativePhone()));
        }

        if (request.streetAddress() != null) {
            customer.setStreetAddress(request.streetAddress());
        }

        if (request.suburb() != null) {
            customer.setSuburb(trimToNull(request.suburb()));
        }

        if (request.city() != null) {
            customer.setCity(trimToNull(request.city()));
        }

        if (request.province() != null) {
            customer.setProvince(trimToNull(request.province()));
        }

        if (request.postalCode() != null) {
            customer.setPostalCode(trimToNull(request.postalCode()));
        }

        if (request.country() != null) {
            customer.setCountry(trimToNull(request.country()));
        }

        Customer updatedCustomer = customerRepository.save(customer);

        return toCustomerResponse(updatedCustomer, credential);
    }private CustomerResponse toCustomerResponse(
            Customer savedCustomer,
            CustomerCredential savedCredential) {

        return new CustomerResponse(
                savedCustomer.getCustomerId(),
                savedCustomer.getFullName(),
                savedCustomer.getDateOfBirth(),
                savedCustomer.getGender(),
                savedCredential.getLoginEmail(),
                savedCustomer.getPhoneNumber(),
                savedCustomer.getAlternativePhone(),
                savedCustomer.getStreetAddress(),
                savedCustomer.getSuburb(),
                savedCustomer.getCity(),
                savedCustomer.getProvince(),
                savedCustomer.getPostalCode(),
                savedCustomer.getCountry(),
                savedCustomer.getAccountStatus(),
                savedCustomer.getCreated_at(),
                savedCustomer.getUpdated_at()
        );
    }
}
