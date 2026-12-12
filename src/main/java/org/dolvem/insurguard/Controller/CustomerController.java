package org.dolvem.insurguard.Controller;

import jakarta.validation.Valid;
import org.dolvem.insurguard.DTOs.Request.CustomerRegistrationRequest;
import org.dolvem.insurguard.DTOs.Response.CustomerResponse;
import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Services.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    private  final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }
    @PostMapping("/register")
    public ResponseEntity<CustomerResponse> registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequest request){
       CustomerResponse response = customerService.registerCustomer(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
