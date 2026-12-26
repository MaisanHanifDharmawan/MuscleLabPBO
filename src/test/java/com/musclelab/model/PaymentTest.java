package com.musclelab.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.musclelab.payment.BankTransferSimulation;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaymentTest {

    private Membership membership() {
        return new Membership("member-1", MembershipType.BASIC, 200_000, 1, List.of("Akses gym"));
    }

    private Payment newPayment(boolean simulateOk) {
        Membership membership = membership();
        Payment payment = new Payment("member-1", membership.getMembershipId(),
                membership.calculatePrice(), "BANK_TRANSFER");
        payment.setMembership(membership);
        payment.setStrategy(new BankTransferSimulation(simulateOk));
        return payment;
    }

    @Test
    void processPayment_success_setsSuccessAndVerifyTrue() {
        Payment payment = newPayment(true);

        assertThat(payment.processPayment()).isTrue();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.verify()).isTrue();
    }

    @Test
    void processPayment_failure_setsFailedAndVerifyFalse() {
        Payment payment = newPayment(false);

        assertThat(payment.processPayment()).isFalse();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(payment.verify()).isFalse();
    }

    @Test
    void processPayment_onSuccessPayment_isIdempotent() {
        Payment payment = newPayment(true);
        payment.processPayment();

        payment.setStrategy(new BankTransferSimulation(false));
        assertThat(payment.processPayment()).isTrue();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
    }

    @Test
    void verify_amountMismatch_returnsFalse() {
        Membership membership = membership();
        Payment payment = new Payment("member-1", membership.getMembershipId(), 1.0, "CARD");
        payment.setMembership(membership);
        payment.setStrategy(new BankTransferSimulation(true));
        payment.processPayment();

        assertThat(payment.verify()).isFalse();
    }

    @Test
    void generateInvoice_onlyForSuccessAndAtMostOne() {
        Payment failed = newPayment(false);
        failed.processPayment();
        assertThatThrownBy(failed::generateInvoice)
                .isInstanceOf(IllegalStateException.class);

        Payment success = newPayment(true);
        success.processPayment();
        Invoice first = success.generateInvoice();
        Invoice second = success.generateInvoice();

        assertThat(first).isSameAs(second);
        assertThat(first.getTotalAmount()).isEqualTo(200_000.0);
        assertThat(first.getPaymentId()).isEqualTo(success.getPaymentId());
    }

    @Test
    void refundPayment_onlyFromSuccess() {
        Payment failed = newPayment(false);
        failed.processPayment();
        assertThat(failed.refundPayment()).isFalse();
        assertThat(failed.getStatus()).isEqualTo(PaymentStatus.FAILED);

        Payment success = newPayment(true);
        success.processPayment();
        assertThat(success.refundPayment()).isTrue();
        assertThat(success.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(success.verify()).isFalse();
    }
}
