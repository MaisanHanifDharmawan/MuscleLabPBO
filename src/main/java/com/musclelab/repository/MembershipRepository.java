package com.musclelab.repository;

import com.musclelab.model.Membership;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipRepository extends JpaRepository<Membership, String> {

    /** Satu member paling banyak satu membership (aturan #3, 1 ke 0..1). */
    Optional<Membership> findByMemberId(String memberId);

    boolean existsByMemberId(String memberId);
}
