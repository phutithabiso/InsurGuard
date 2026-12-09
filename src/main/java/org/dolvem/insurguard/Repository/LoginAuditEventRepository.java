package org.dolvem.insurguard.Repository;

import org.dolvem.insurguard.Entity.Enums.AuditResult;
import org.dolvem.insurguard.Entity.Enums.EventType;
import org.dolvem.insurguard.Entity.LoginAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface LoginAuditEventRepository extends JpaRepository<LoginAuditEvent, UUID> {
    List<LoginAuditEvent> findByCustomerCustomerId(UUID customerId);
    List<LoginAuditEvent> findAllByEventType(EventType eventType);
    List<LoginAuditEvent> findAllByResult(AuditResult auditResult);
    List<LoginAuditEvent> findAllByCustomerIdAndEventType(
            UUID customerId,
            EventType eventType);
    List<LoginAuditEvent> findAllByEventTimeBetween(
            Instant startTime,
            Instant endTime
    );

}
