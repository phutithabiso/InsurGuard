package org.dolvem.insurguard.DTOs.Response;

public record CustomerRegistrationResponse(
        CustomerResponse customer,
        CustomerIdentityResponse identity
) {
}
