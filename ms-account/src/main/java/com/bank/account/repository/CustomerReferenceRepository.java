package com.bank.account.repository;

import com.bank.account.entity.CustomerReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerReferenceRepository extends JpaRepository<CustomerReference, Long> {
    boolean existsByCustomerId(String customerId);
    Optional<CustomerReference> findByCustomerId(String customerId);
}
