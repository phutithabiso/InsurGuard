package org.dolvem.insurguard.Repository;

import org.dolvem.insurguard.Entity.CustomerRole;
import org.dolvem.insurguard.Entity.Enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRoleRepository extends JpaRepository<CustomerRole, UUID> {
     List<CustomerRole> findAllByCustomerCustomerId(UUID customerId);
     List<CustomerRole> findAllByRoleName(RoleName roleName);

     boolean existsByCustomerCustomerIdAndRoleName(
             UUID customerId,
             RoleName roleName);
     Optional<CustomerRole> findByCustomerCustomerIdAndRoleName(
             UUID customerId,
             RoleName roleName
     );

}
