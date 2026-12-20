package org.dolvem.insurguard.Controller;

import jakarta.validation.Valid;
import org.dolvem.insurguard.DTOs.Request.CustomerIdentityRequest;
import org.dolvem.insurguard.DTOs.Response.CustomerIdentityResponse;
import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Repository.CustomerCredentialRepository;
import org.dolvem.insurguard.Repository.CustomerIdentityRepository;
import org.dolvem.insurguard.Services.CustomerIdentityService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("api/v1/customer/me/identity")
@CrossOrigin("http://localhost:5173")
public class CustomerIdentityController {
    private final CustomerIdentityService identityService;
    private final CustomerCredentialRepository repository;

    public CustomerIdentityController(CustomerIdentityService identityService, CustomerCredentialRepository  repository) {
        this.identityService = identityService;
        this.repository = repository;
    }
    @PostMapping
    public ResponseEntity<CustomerIdentityResponse> submitIdentity(
            @Valid @RequestBody CustomerIdentityRequest request, Authentication authentication
            ){
        CustomerCredential credential =  getAuthenticatedCredential(authentication);
        CustomerIdentityResponse response = identityService.submitIdentity(
                credential.getCustomer().getCustomerId(),request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<CustomerIdentityResponse> getCustomerIdentity(
            Authentication authentication
    ){
        CustomerCredential credential =  getAuthenticatedCredential(authentication);
        CustomerIdentityResponse response = identityService.getCustomerIdentity(
                credential.getCustomer().getCustomerId()
        );
        return ResponseEntity.ok(response);
    }

    private CustomerCredential getAuthenticatedCredential(
            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("Authentication is required"
            );
        }

        return repository.findByLoginEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new org.springframework.security.access.AccessDeniedException("Authenticated customer account was not found"
                )
        );
    }
}
