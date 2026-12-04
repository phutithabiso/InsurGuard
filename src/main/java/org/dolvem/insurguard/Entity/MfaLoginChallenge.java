package org.dolvem.insurguard.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name= "mfa_login_challenges")
@Getter
@Setter
@NoArgsConstructor

public class MfaLoginChallenge {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name ="challenge_id", nullable=false,updatable=false)
    private UUID challengeId;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name= "customer_id",nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name ="mfa_id", nullable = false)
    private MfaCredential mfaCredential;

    @Column(name= "create_at", nullable = false)
    private Instant createAt;

    @Column(name= "expiresAt", nullable = false)
    private Instant expiresAt;

    @Column(name = "consumeAt")
    private Instant consumeAt;

    @Column(name ="failed_attempts", nullable = false)
    private int failedAttempts = 0;

    @Column(name = "verfication_code_hash",length=255)
    private String verificationCodeHash;


}
