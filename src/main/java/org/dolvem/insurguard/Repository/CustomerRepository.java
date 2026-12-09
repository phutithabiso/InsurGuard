package org.dolvem.insurguard.Repository;

import org.dolvem.insurguard.Entity.Enums.AccountStatus;
import org.dolvem.insurguard.Entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    List<Customer> findByAccountStatus(AccountStatus accountStatus);
}
