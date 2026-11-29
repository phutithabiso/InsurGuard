package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.DTOs.CustomerProfileUpdateRequest;
import org.dolvem.insurguard.DTOs.CustomerRegistrationRequest;
import org.dolvem.insurguard.DTOs.CustomerResponse;
import org.dolvem.insurguard.Entity.Customer;

import java.util.UUID;

public interface CustomerService {
    CustomerResponse registerCustomer(CustomerRegistrationRequest request);
    CustomerResponse getCustomerProfile(UUID customerId);
    CustomerResponse updateCustomerProfile(UUID customerId, CustomerProfileUpdateRequest request);

}
