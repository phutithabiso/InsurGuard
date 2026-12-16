package org.dolvem.insurguard.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.dolvem.insurguard.Entity.Enums.IdentityType;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table
@Getter
@Setter
@NoArgsConstructor
public class CustomerIdentity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID identityId;

    @OneToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(
        name= "Customer_id", nullable = false, unique = true

    )
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name="identity_type", nullable = false, length = 30)
    private IdentityType identityType;

    @Column(name = "encrypted_identity_number",
            nullable = false, length = 1000)
    private String encryptedIdentityNumber;

    @Column(name = "issuing_country", nullable = false, length = 100)
    private String issuingCountry;

    @Column(name = "nationality", nullable = false, length = 100)
    private String nationality;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;


    @PrePersist
    public void prePersist() {
        this.submittedAt = Instant.now();


    }


}
