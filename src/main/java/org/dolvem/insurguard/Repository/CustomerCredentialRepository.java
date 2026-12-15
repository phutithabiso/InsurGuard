package org.dolvem.insurguard.Repository;

import org.dolvem.insurguard.Entity.Enums.CredentialStatus;
import org.dolvem.insurguard.Entity.CustomerCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
@Repository
public interface CustomerCredentialRepository extends JpaRepository<CustomerCredential, UUID> {
     Optional<CustomerCredential> findByLoginEmail(String loginEmail);
     boolean existsByLoginEmail(String loginEmail);
     Optional<CustomerCredential> findByCustomerCustomerId(UUID customerId);
     boolean existsByCustomerCustomerId(UUID customerId);

     // let find credential by current status
     Optional<CustomerCredential> findByCredentialStatus(
             CredentialStatus credentialStatus
     );

}
