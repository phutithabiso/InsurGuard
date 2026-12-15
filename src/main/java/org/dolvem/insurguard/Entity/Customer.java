package org.dolvem.insurguard.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.dolvem.insurguard.Entity.Enums.AccountStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name="InsureCustomers")
@Getter
@Setter
@NoArgsConstructor()
public class Customer {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    @Column(name = "customer_id", updatable = false, nullable = false)
    private UUID customerId;
    @NotBlank(message = "First Name is Required")
    @Column(name = "first_name", nullable = false)
    @Size(min = 2, max = 120, message = "First Name must contain 2 to 120 character")
    private String fullName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Size(max = 30)
    @Column(name = "gender", length = 30)
    private String gender;

    @NotNull(message = "Phone Number is required")
    @Column(name="phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Size(max = 20)
    @Column(name = "alternative_phone", length = 20)
    private String alternativePhone;

    // Residential address

    @Size(max = 255)
    @Column(name = "street_address", length = 255)
    private String streetAddress;

    @Size(max = 100)
    @Column(name = "suburb", length = 100)
    private String suburb;

    @Size(max = 100)
    @Column(name = "city", length = 100)
    private String city;

    @Size(max = 100)
    @Column(name = "province", length = 100)
    private String province;

    @Size(max = 20)
    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Size(max = 100)
    @Column(name = "country", length = 100)
    private String country;

    // Account information
    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false,length = 30)
    private AccountStatus accountStatus;



    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant created_at;

    @Column(name = "updated_at", nullable = false)
    private Instant updated_at;

    public Customer(String fullName, AccountStatus accountStatus, String phoneNumber) {
        this.fullName = fullName;
        this.accountStatus = accountStatus;
        this.phoneNumber = phoneNumber;
    }
    @PrePersist
    public void prePersist() {
        this.created_at = Instant.now();
        this.updated_at = Instant.now();

        if(this.accountStatus == null){
            this.accountStatus = AccountStatus.PENDING;
        }
    }
    @PreUpdate
    public void preUpdate() {
        this.updated_at = Instant.now();
    }


}
