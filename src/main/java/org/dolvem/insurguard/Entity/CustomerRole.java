package org.dolvem.insurguard.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.dolvem.insurguard.Entity.Enums.RoleName;

import java.util.UUID;

@Entity
@Table(
        name = "customer_roles",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_customer_role",
                        columnNames = {"customer_id", "role_name"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class CustomerRole {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "role_id", updatable = false, nullable = false)
    private UUID roleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", nullable = false, length = 30)
    private RoleName roleName;

}
