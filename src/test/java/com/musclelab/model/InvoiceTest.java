package com.musclelab.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.musclelab.payment.EWalletSimulation;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.Test;

class InvoiceTest {

    private Invoice successfulInvoice() {
        Membership membership = new Membership("member-1", MembershipType.BASIC, 200_000, 1, List.of());
        Payment payment = new Payment("member-1", membership.getMembershipId(),
                membership.calculatePrice(), "E_WALLET");
        payment.setMembership(membership);
        payment.setStrategy(new EWalletSimulation(true));
        payment.processPayment();
        return payment.generateInvoice();
    }

    @Test
    void exportCsv_writesInvoiceRow() throws Exception {
        File file = successfulInvoice().export("CSV");

        String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        assertThat(content).contains("invoice_id,payment_id,member_id,tanggal,total");
        assertThat(content).contains("member-1");
        assertThat(content).contains("200000.0");
        assertThat(file.getName()).endsWith(".csv");
    }

    @Test
    void exportTxt_writesReadableDetails() throws Exception {
        Invoice invoice = successfulInvoice();

        File file = invoice.export("txt");
        String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);

        assertThat(content).contains("invoice_id: " + invoice.getInvoiceId());
        assertThat(content).contains("total: 200000.0");
    }

    @Test
    void export_unknownFormat_isRejectedWithClearMessage() {
        Invoice invoice = successfulInvoice();

        assertThatThrownBy(() -> invoice.export("PDF"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tidak dikenal");
        assertThatThrownBy(() -> invoice.export("  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getInvoiceDetails_containsKeyFields() {
        assertThat(successfulInvoice().getInvoiceDetails())
                .contains("Invoice")
                .contains("payment=")
                .contains("total=200000.0");
    }
}
