package org.dolvem.insurguard.DTOs;

import org.dolvem.insurguard.Entity.AuditResult;
import org.dolvem.insurguard.Entity.EventType;

import java.time.Instant;
import java.util.UUID;

public record LoginAuditResponse(
        UUID auditId,
        UUID customerId,
        EventType eventType,
        Instant eventTime,
        String sourceIp,
        String deviceInformation,
        AuditResult result,
        String correlationId
) {
}
