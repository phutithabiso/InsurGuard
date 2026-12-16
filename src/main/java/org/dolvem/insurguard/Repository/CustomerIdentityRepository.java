package org.dolvem.insurguard.Repository;

import org.dolvem.insurguard.Entity.CustomerIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerIdentityRepository extends JpaRepository<CustomerIdentity, UUID> {

    Optional<CustomerIdentity> findByCustomer_CustomerId(UUID customerId);
    boolean existsByCustomer_CustomerId(UUID customerId);
}
