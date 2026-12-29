package com.musclelab.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.Membership;
import com.musclelab.model.MembershipStatus;
import com.musclelab.model.MembershipType;
import com.musclelab.model.Payment;
import com.musclelab.model.PaymentStatus;
import com.musclelab.repository.InvoiceRepository;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

@SpringBootTest
class PaymentServiceTest {

    private static final String[] TEST_MEMBERS = {"member-bayar", "member-lain"};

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
        cleanMembers();
    }

    @AfterEach
    void cleanAfter() {
        SecurityContextHolder.clearContext();
        cleanMembers();
    }

    private void cleanMembers() {
        for (String memberId : TEST_MEMBERS) {
            paymentRepository.findByMemberIdOrderByPaymentDateDesc(memberId)
                    .forEach(p -> paymentRepository.delete(p));
            membershipRepository.findByMemberId(memberId)
                    .ifPresent(m -> membershipRepository.delete(m));
        }
    }

    private void authenticate(String username, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    @Test
    void payNow_success_activatesMembershipAndCreatesInvoice() {
        membershipService.pilihMembership("member-bayar", MembershipType.BASIC);

        PaymentResult result = paymentService.payNow("member-bayar", "BANK_TRANSFER");

        assertThat(result.success()).isTrue();
        assertThat(result.payment().getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        Membership membership = membershipRepository.findByMemberId("member-bayar").orElseThrow();
        assertThat(membership.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        assertThat(membership.getTanggalBerakhir()).isEqualTo(LocalDate.now().plusMonths(1));
        assertThat(membershipService.isActive("member-bayar")).isTrue();
        assertThat(invoiceRepository.findByPaymentPaymentId(result.payment().getPaymentId()))
                .isPresent()
                .get()
                .extracting(inv -> inv.getTotalAmount())
                .isEqualTo(200_000.0);
    }

    @Test
    void pay_twiceOnSamePayment_isIdempotentSingleInvoiceAndNoDoubleExtension() {
        membershipService.pilihMembership("member-bayar", MembershipType.BASIC);
        Payment payment = paymentService.createPayment("member-bayar", "E_WALLET");

        PaymentResult first = paymentService.pay(payment.getPaymentId(), "member-bayar");
        LocalDate endAfterFirst = membershipRepository.findByMemberId("member-bayar").orElseThrow()
                .getTanggalBerakhir();
        PaymentResult second = paymentService.pay(payment.getPaymentId(), "member-bayar");

        assertThat(first.success()).isTrue();
        assertThat(second.success()).isTrue();
        assertThat(membershipRepository.findByMemberId("member-bayar").orElseThrow().getTanggalBerakhir())
                .isEqualTo(endAfterFirst);
        assertThat(invoiceRepository.findAllByPaymentMemberIdOrderByInvoiceDateDesc("member-bayar"))
                .hasSize(1);
    }

    @Test
    void payNow_renewal_extendsFromPreviousEndDate() {
        membershipService.pilihMembership("member-bayar", MembershipType.STANDARD);
        paymentService.payNow("member-bayar", "CARD");
        LocalDate firstEnd = membershipRepository.findByMemberId("member-bayar").orElseThrow()
                .getTanggalBerakhir();

        MembershipChoice renewal = membershipService.pilihMembership("member-bayar", MembershipType.STANDARD);
        assertThat(renewal.renewal()).isTrue();
        PaymentResult second = paymentService.payNow("member-bayar", "CARD");

        assertThat(second.success()).isTrue();
        assertThat(membershipRepository.findByMemberId("member-bayar").orElseThrow().getTanggalBerakhir())
                .isEqualTo(firstEnd.plusMonths(6));
    }

    @Test
    void pay_byOtherMember_isRejectedAndPaymentStaysPending() {
        membershipService.pilihMembership("member-bayar", MembershipType.BASIC);
        Payment payment = paymentService.createPayment("member-bayar", "BANK_TRANSFER");

        PaymentResult result = paymentService.pay(payment.getPaymentId(), "member-lain");

        assertThat(result.success()).isFalse();
        assertThat(paymentRepository.findById(payment.getPaymentId()).orElseThrow().getStatus())
                .isEqualTo(PaymentStatus.PENDING);
        assertThat(membershipService.isActive("member-bayar")).isFalse();
    }

    @Test
    void refund_byAdmin_refundsAndDeactivatesMembership_byMember_isRejected() {
        membershipService.pilihMembership("member-bayar", MembershipType.BASIC);
        PaymentResult paid = paymentService.payNow("member-bayar", "BANK_TRANSFER");
        assertThat(paid.success()).isTrue();

        authenticate("member-bayar", "MEMBER");
        PaymentResult byMember = paymentService.refundPayment(paid.payment().getPaymentId());
        assertThat(byMember.success()).isFalse();
        assertThat(paymentRepository.findById(paid.payment().getPaymentId()).orElseThrow().getStatus())
                .isEqualTo(PaymentStatus.SUCCESS);

        authenticate("admin-1", "ADMIN");
        PaymentResult byAdmin = paymentService.refundPayment(paid.payment().getPaymentId());
        assertThat(byAdmin.success()).isTrue();
        assertThat(paymentRepository.findById(paid.payment().getPaymentId()).orElseThrow().getStatus())
                .isEqualTo(PaymentStatus.REFUNDED);
        assertThat(membershipService.isActive("member-bayar")).isFalse();
    }

    @Test
    void exportMyInvoice_otherMembersInvoice_isRejected() {
        membershipService.pilihMembership("member-bayar", MembershipType.BASIC);
        PaymentResult paid = paymentService.payNow("member-bayar", "BANK_TRANSFER");
        String invoiceId = invoiceRepository.findByPaymentPaymentId(paid.payment().getPaymentId())
                .orElseThrow().getInvoiceId();

        assertThat(paymentService.exportMyInvoice(invoiceId, "member-bayar", "CSV")).exists();
        org.assertj.core.api.Assertions.assertThatThrownBy(
                () -> paymentService.exportMyInvoice(invoiceId, "member-lain", "CSV"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
