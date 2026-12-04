package com.mcs.motor_claim_system.claim.repository;

import com.mcs.motor_claim_system.claim.entity.Claim;
import com.mcs.motor_claim_system.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByClaimNumber(String claimNumber);

    List<Claim> findByUser(User user);

    boolean existsByClaimNumber(String claimNumber);

    Optional<Claim> findByIdAndUser(Long id, User user);

    Optional<Claim> findByClaimNumberAndUser(
            String claimNumber, User user);

    List<Claim> user(User user);
}
