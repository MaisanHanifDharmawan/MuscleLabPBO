package com.musclelab.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.MembershipStatus;
import com.musclelab.model.MembershipType;
import com.musclelab.model.PaymentStatus;
import com.musclelab.repository.InvoiceRepository;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Konteks terpisah dengan simulasi selalu gagal (T2.5): pembayaran gagal
 * tidak mengubah status membership dan tidak membuat invoice.
 */
@SpringBootTest(properties = "musclelab.payment.simulation-result=fail")
class PaymentFailureFlowTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @BeforeEach
    void clean() {
        cleanMember();
    }

    @AfterEach
    void cleanAfter() {
        cleanMember();
    }

    private void cleanMember() {
        paymentRepository.findByMemberIdOrderByPaymentDateDesc("member-gagal")
                .forEach(p -> paymentRepository.delete(p));
        membershipRepository.findByMemberId("member-gagal")
                .ifPresent(m -> membershipRepository.delete(m));
    }

    @Test
    void payNow_simulationFails_membershipUnchangedAndNoInvoice() {
        membershipService.pilihMembership("member-gagal", MembershipType.BASIC);

        PaymentResult result = paymentService.payNow("member-gagal", "CARD");

        assertThat(result.success()).isFalse();
        assertThat(result.payment().getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(membershipRepository.findByMemberId("member-gagal").orElseThrow().getStatus())
                .isEqualTo(MembershipStatus.INACTIVE);
        assertThat(membershipService.isActive("member-gagal")).isFalse();
        assertThat(invoiceRepository.findAllByPaymentMemberIdOrderByInvoiceDateDesc("member-gagal"))
                .isEmpty();
    }
}
