package org.example.repository;

import org.example.model.LoyaltyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoyaltyRepository extends JpaRepository<LoyaltyStatus, Long> {
    Optional<LoyaltyStatus> findByCustomerEmail(String customerEmail);
}