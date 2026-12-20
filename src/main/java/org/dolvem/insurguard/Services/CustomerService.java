package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.DTOs.Request.CustomerProfileUpdateRequest;
import org.dolvem.insurguard.DTOs.Request.CustomerRegistrationRequest;
import org.dolvem.insurguard.DTOs.Response.CustomerRegistrationResponse;
import org.dolvem.insurguard.DTOs.Response.CustomerResponse;

import java.util.UUID;

public interface CustomerService {
    CustomerRegistrationResponse registerCustomer(
            CustomerRegistrationRequest request);
    CustomerResponse getCustomerProfile(UUID customerId);
    CustomerResponse updateCustomerProfile(UUID customerId, CustomerProfileUpdateRequest request);

}
