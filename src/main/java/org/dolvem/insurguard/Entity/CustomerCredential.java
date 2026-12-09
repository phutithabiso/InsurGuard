package org.dolvem.insurguard.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.dolvem.insurguard.Entity.Enums.CredentialStatus;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name ="customerCredentials",
uniqueConstraints = {
        @UniqueConstraint(
                name ="uk_customer_crediantial_email",
        columnNames = "login_email"),
        @UniqueConstraint(name = "uk_customer_credential_customer",
        columnNames = "customer_id")
})
@Getter
@Setter
@NoArgsConstructor()
public class CustomerCredential {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "credential_id", nullable = false, updatable = false)
    public UUID credentialId;

    @OneToOne(fetch =  FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false,unique = false)
    private Customer customer;

    @NotBlank(message = "Email is Required")
    @Email(message = "Enter vaild email address")
    @Column(name ="login_email", nullable = false, length = 254)
    private String loginEmail;

    @NotBlank(message = "Password is required")
    @Column(name = "password_hash",  nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name="creadential_status", nullable = false, length = 30)
    private CredentialStatus credentialStatus;

    @Column(name ="email_verified_at")
    private Instant email_verified_at;

    @Column(name ="password_changed_at", nullable = false)
    private Instant password_changed_at;

    @Column( name="passwordResetRequired", nullable = false)
    private boolean passwordResetRequired;

    @Column(name = "last_successful_login_at")
    private Instant last_successful_login_at;

    @Column(name =" created_at", nullable = false, updatable = false)
    private Instant created_at;

    @Column(name = "updated_at", nullable = false)
    private Instant updated_at;

    public CustomerCredential(Customer customer, String loginEmail, String passwordHash) {
        this.customer = customer;
        this.loginEmail = loginEmail;
        this.passwordHash = passwordHash;
        this.credentialStatus = CredentialStatus.PENDING_VERIFICATION;
        this.passwordResetRequired = false;
    }
    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        this.created_at = now;
        this.updated_at = now;
        if(this.password_changed_at == null) {
            this.password_changed_at = now;
        }
        if(this.credentialStatus == null) {
            this.credentialStatus = CredentialStatus.PENDING_VERIFICATION;
        }
    }
    @PreUpdate
    public void preUpdate() {
        this.updated_at = Instant.now();
    }
}
