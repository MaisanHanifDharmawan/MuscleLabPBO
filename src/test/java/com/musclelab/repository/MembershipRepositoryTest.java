package com.musclelab.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.Invoice;
import com.musclelab.model.Membership;
import com.musclelab.model.MembershipType;
import com.musclelab.model.Payment;
import com.musclelab.payment.CardSimulation;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class MembershipRepositoryTest {

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Test
    void membershipFindByMemberIdAndBenefitsPersist() {
        Membership membership = new Membership("member-9", MembershipType.PREMIUM, 500_000, 12,
                List.of("Semua fasilitas", "2 sesi PT"));
        membership.activate();
        membershipRepository.save(membership);

        Membership loaded = membershipRepository.findByMemberId("member-9").orElseThrow();
        assertThat(loaded.getBenefits()).containsExactly("Semua fasilitas", "2 sesi PT");
        assertThat(membershipRepository.existsByMemberId("member-9")).isTrue();
        assertThat(membershipRepository.existsByMemberId("member-lain")).isFalse();
    }

    @Test
    void paymentInvoiceCascadePersistAndDelete() {
        Membership membership = new Membership("member-9", MembershipType.BASIC, 200_000, 1, List.of());
        membershipRepository.save(membership);

        Payment payment = new Payment("member-9", membership.getMembershipId(),
                membership.calculatePrice(), "CARD");
        payment.setMembership(membership);
        payment.setStrategy(new CardSimulation(true));
        payment.processPayment();
        Invoice invoice = payment.generateInvoice();
        paymentRepository.save(payment);

        assertThat(invoiceRepository.findByPaymentPaymentId(payment.getPaymentId())).isPresent();
        assertThat(invoiceRepository.findAllByPaymentMemberIdOrderByInvoiceDateDesc("member-9"))
                .hasSize(1);
        assertThat(paymentRepository.findByMemberIdOrderByPaymentDateDesc("member-9"))
                .extracting(Payment::getPaymentId)
                .containsExactly(payment.getPaymentId());

        paymentRepository.deleteById(payment.getPaymentId());
        assertThat(invoiceRepository.findById(invoice.getInvoiceId())).isNotPresent();
    }
}
