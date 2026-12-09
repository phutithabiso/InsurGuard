package org.dolvem.insurguard.DTOs.Response;

import org.dolvem.insurguard.Entity.Enums.AuditResult;
import org.dolvem.insurguard.Entity.Enums.EventType;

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
