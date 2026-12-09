package org.dolvem.insurguard.Entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.dolvem.insurguard.Entity.Enums.MfaMethod;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "mfa_credentials")
@Getter
@Setter
@NoArgsConstructor
public class MfaCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "mfa_id", updatable = false, nullable = false)
    private UUID mfaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false
    )
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 30)
    private MfaMethod method;

    @NotBlank
    @Size(max = 255)
    @Column(name = "credential_reference", nullable = false, length = 500)
    private String credentialReference;

    @Column(name = "enabled_at")
    private Instant enabledAt;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = false;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Column(name = "encrypted_secret", nullable = false, length = 512)
    private String encryptedSecret;
}
