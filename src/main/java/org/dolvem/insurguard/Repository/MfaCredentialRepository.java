
package org.dolvem.insurguard.Repository;

import org.dolvem.insurguard.Entity.Enums.MfaMethod;
import org.dolvem.insurguard.Entity.MfaCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface MfaCredentialRepository extends JpaRepository<MfaCredential, UUID> {

    List<MfaCredential> findAllByCustomerCustomerId(UUID customerId);
    List<MfaCredential> findAllByCustomerCustomerIdAndEnabledTrue(UUID customerId);
    List<MfaCredential> findAllByCustomerCustomerIdAndMethod(

            UUID customerId, MfaMethod method);
    Optional<MfaCredential> findByMfaIdAndCustomerCustomerId(
            UUID mfaId,
            UUID customerId);
    boolean existsByCustomerCustomerIdAndMethod(
            UUID customerId,
            MfaMethod method);
}
