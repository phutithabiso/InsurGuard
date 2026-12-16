package org.dolvem.insurguard.Services.implementation;

import jakarta.persistence.EntityNotFoundException;
import org.dolvem.insurguard.DTOs.Request.CustomerIdentityRequest;
import org.dolvem.insurguard.DTOs.Response.CustomerIdentityResponse;
import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.CustomerIdentity;
import org.dolvem.insurguard.Repository.CustomerIdentityRepository;
import org.dolvem.insurguard.Repository.CustomerRepository;
import org.dolvem.insurguard.Services.CustomerIdentityService;
import org.dolvem.insurguard.Services.IdentityEncryptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
@Service
public class CustomerIdentityServiceImpl implements CustomerIdentityService {
    private final CustomerIdentityRepository repository;
    private final CustomerRepository customerRepository;
    private final IdentityEncryptionService encryptionService;

    public CustomerIdentityServiceImpl(CustomerIdentityRepository repository, CustomerRepository customerRepository, IdentityEncryptionService encryptionService) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.encryptionService = encryptionService;
    }

    @Override
    @Transactional
    public CustomerIdentityResponse submitIdentity(UUID customerId, CustomerIdentityRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(()-> new EntityNotFoundException("Customer not found"));

        if(repository.existsByCustomer_CustomerId(customerId)){
            throw new IllegalStateException("Identity details have already been submitted");
        }
        CustomerIdentity identity = new CustomerIdentity();
        identity.setCustomer(customer);
        identity.setIdentityType(request.identityType());
        identity.setEncryptedIdentityNumber(encryptionService.encrypt(request.identityNumber()));
        identity.setIssuingCountry(request.issuingCountry());
        identity.setNationality(request.nationality().trim());

        CustomerIdentity saveIdentity = repository.save(identity);


        return toResponse(saveIdentity);
    }


    @Override
    @Transactional(readOnly = true)
    public CustomerIdentityResponse getCustomerIdentity(UUID customerId) {
        CustomerIdentity identity = repository
                .findByCustomer_CustomerId(customerId)
                .orElseThrow(()-> new EntityNotFoundException("Customer identity not found"));

        return toResponse(identity);
    }

    private CustomerIdentityResponse toResponse(CustomerIdentity saveIdentity) {
        String encrypedNumber =  saveIdentity.getEncryptedIdentityNumber();
        String identityNumber = encryptionService.decrypt(encrypedNumber);

        return  new CustomerIdentityResponse(
                saveIdentity.getIdentityId(),
                saveIdentity.getCustomer().getCustomerId(),
                saveIdentity.getIdentityType(),
                maskIdentityNumber(identityNumber),
                saveIdentity.getIssuingCountry(),
                saveIdentity.getNationality(),
                saveIdentity.getSubmittedAt()

        );
    }
    private String maskIdentityNumber( String identityNumber){
        if(identityNumber == null || identityNumber.isEmpty()){
            return "*****";
        }
        int  visibleCharacter = Math.min(4, identityNumber.length());
        return "*".repeat(identityNumber.length() - visibleCharacter)
                + identityNumber.substring(
                identityNumber.length() - visibleCharacter
        );

    }
}
