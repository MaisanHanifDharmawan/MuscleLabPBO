package com.musclelab.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.musclelab.model.MembershipStatus;
import com.musclelab.model.MembershipType;
import com.musclelab.repository.InvoiceRepository;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import com.musclelab.service.MembershipChoice;
import com.musclelab.service.PaymentResult;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MembershipControllerTest {

    @Autowired
    private MembershipController membershipController;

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
        paymentRepository.findByMemberIdOrderByPaymentDateDesc("member-ctrl")
                .forEach(p -> paymentRepository.delete(p));
        membershipRepository.findByMemberId("member-ctrl")
                .ifPresent(m -> membershipRepository.delete(m));
    }

    @Test
    void pilihDanBayarLewatController_alurLengkapAktifDanInvoiceAda() {
        assertThat(membershipController.listPlans()).hasSize(3);

        MembershipChoice choice = membershipController.pilihMembership("member-ctrl", MembershipType.BASIC);
        assertThat(choice.membership().getStatus()).isEqualTo(MembershipStatus.INACTIVE);

        PaymentResult result = membershipController.bayarSekarang("member-ctrl", "E_WALLET");

        assertThat(result.success()).isTrue();
        assertThat(membershipController.getMembershipSaya("member-ctrl").orElseThrow().getStatus())
                .isEqualTo(MembershipStatus.ACTIVE);
        assertThat(membershipController.riwayatPembayaran("member-ctrl")).hasSize(1);
        assertThat(membershipController.riwayatInvoice("member-ctrl")).hasSize(1);
    }

    @Test
    void eksporInvoice_milikSendiriCsvBerisiData_invoiceMemberLainDitolak() throws Exception {
        membershipController.pilihMembership("member-ctrl", MembershipType.BASIC);
        membershipController.bayarSekarang("member-ctrl", "BANK_TRANSFER");
        String invoiceId = invoiceRepository
                .findAllByPaymentMemberIdOrderByInvoiceDateDesc("member-ctrl").get(0).getInvoiceId();

        String csv = Files.readString(
                membershipController.eksporInvoice(invoiceId, "member-ctrl", "CSV").toPath(),
                StandardCharsets.UTF_8);
        assertThat(csv).contains("member-ctrl");

        assertThatThrownBy(() -> membershipController.eksporInvoice(invoiceId, "member-lain", "CSV"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> membershipController.eksporInvoice(invoiceId, "member-ctrl", "PDF"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tidak dikenal");
    }
}
