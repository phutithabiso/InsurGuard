package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.DTOs.Request.CustomerIdentityRequest;
import org.dolvem.insurguard.DTOs.Response.CustomerIdentityResponse;

import java.util.UUID;

public interface CustomerIdentityService {
    CustomerIdentityResponse submitIdentity(UUID customerId, CustomerIdentityRequest request);
        CustomerIdentityResponse getCustomerIdentity(UUID customerId);

}
