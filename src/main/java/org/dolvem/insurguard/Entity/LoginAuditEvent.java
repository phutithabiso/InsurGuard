package org.dolvem.insurguard.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.dolvem.insurguard.Entity.Enums.AuditResult;
import org.dolvem.insurguard.Entity.Enums.EventType;

import java.time.Instant;

@Entity
@Table(name = "login_audit")
@Getter
@Setter
@NoArgsConstructor()
public class LoginAuditEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id", nullable = false, updatable = false)
    private Long auditId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name="event_type", nullable = false, length = 50)
    private EventType eventType;


    @Column(name = "event_time", nullable = false, updatable = false)
    private Instant eventTime;

    @Size(max = 45)
    @Column(name = "source_ip", length = 45)
    private String sourceIp;

    @Size(max = 500)
    @Column(name = "device_information", length = 500)
    private String deviceInformation;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 30)
    private AuditResult result;

    @Column(name = "correlation_id", nullable = false, length = 100)
    private String correlationId;

    @PrePersist
    protected void onCreate() {
        if (eventTime == null) {
            eventTime = Instant.now();
        }
    }
}
