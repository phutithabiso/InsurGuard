package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.Enums.AuditResult;
import org.dolvem.insurguard.Entity.Enums.EventType;

public interface LoginAuditService {
    void record(
            Customer customer,
            EventType eventType,
            AuditResult result,
            String sourceIP,
            String deviceInformation,
            String correlationId
    );
}
