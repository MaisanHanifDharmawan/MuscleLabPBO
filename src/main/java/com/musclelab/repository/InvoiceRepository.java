package com.musclelab.repository;

import com.musclelab.model.Invoice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, String> {

    Optional<Invoice> findByPaymentPaymentId(String paymentId);

    List<Invoice> findAllByPaymentMemberIdOrderByInvoiceDateDesc(String memberId);

    List<Invoice> findAllByOrderByInvoiceDateDesc();
}
