package com.mcs.motor_claim_system.claim.repository;

import com.mcs.motor_claim_system.claim.entity.Claim;
import com.mcs.motor_claim_system.claim.entity.ClaimStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimStatusHistoryRepository extends JpaRepository<
        ClaimStatusHistory, Long> {


    List<ClaimStatusHistory> findByClaimOrderByChangedAtAsc(Claim claim);


}
