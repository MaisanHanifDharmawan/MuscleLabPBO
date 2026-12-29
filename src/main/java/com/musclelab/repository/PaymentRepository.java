package com.musclelab.repository;

import com.musclelab.model.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    List<Payment> findByMemberIdOrderByPaymentDateDesc(String memberId);

    List<Payment> findByMembershipIdOrderByPaymentDateDesc(String membershipId);

    List<Payment> findAllByOrderByPaymentDateDesc();
}
