package org.dolvem.insurguard.Services.implementation;

import lombok.RequiredArgsConstructor;
import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.Enums.AuditResult;
import org.dolvem.insurguard.Entity.Enums.EventType;
import org.dolvem.insurguard.Entity.LoginAuditEvent;
import org.dolvem.insurguard.Repository.LoginAuditEventRepository;
import org.dolvem.insurguard.Services.LoginAuditService;

import org.hibernate.validator.constraints.pl.REGON;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class LoginAuditServiceImpl implements LoginAuditService {
    private final LoginAuditEventRepository loginAuditEventRepository;


    @Override
    @Transactional
    public void record(Customer customer, EventType eventType, AuditResult result, String sourceIp, String deviceInformation, String correlationId) {

        if (eventType == null || result == null){
            throw  new IllegalArgumentException("Event type and audit result are required");
        }

        if (sourceIp != null && sourceIp.length() > 45){
            throw   new IllegalArgumentException("Source IP address length exceeds 45 characters");
        }
        String safeDeviceInformation = deviceInformation;
        if( safeDeviceInformation != null && safeDeviceInformation.length() > 500){
            safeDeviceInformation = safeDeviceInformation.substring(0, 500);
        }

        String safeCorrelationId = correlationId;

        if(safeCorrelationId == null || safeCorrelationId.isBlank()){
            safeCorrelationId = UUID.randomUUID().toString();
        }
        if(safeCorrelationId.length()>100){
            throw new IllegalArgumentException("Correlation id length exceeds 100 characters");

        }
        LoginAuditEvent event = new LoginAuditEvent();

        event.setCustomer(customer);
        event.setEventType(eventType);
        event.setResult(result);
        event.setSourceIp(sourceIp);
        event.setDeviceInformation(safeDeviceInformation);
        event.setCorrelationId(safeCorrelationId);

        loginAuditEventRepository.save(event);


    }
}
