package com.musclelab.model;

import com.musclelab.model.contract.Exportable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

/**
 * Invoice pembayaran (AGENTS2.md 6.3): komposisi {@code Payment ◆ Invoice}
 * (1 ke 0..1), hanya dibuat untuk payment SUCCESS (maksimal satu per payment).
 *
 * <p>{@link #export(String)} mendukung {@code "CSV"} dan {@code "TXT"};
 * format lain ditolak dengan pesan yang jelas. PDF bersifat opsional (P2).
 */
@Entity
@Table(name = "invoices")
public class Invoice implements Exportable {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Id
    @Column(name = "invoice_id")
    private String invoiceId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false, unique = true)
    private Payment payment;

    @Column(name = "invoice_date", nullable = false)
    private LocalDateTime invoiceDate;

    @Column(name = "total_amount", nullable = false)
    private double totalAmount;

    protected Invoice() {
        // untuk JPA
    }

    public Invoice(Payment payment) {
        this.invoiceId = UUID.randomUUID().toString();
        this.payment = payment;
        this.invoiceDate = LocalDateTime.now();
        this.totalAmount = payment.getAmount();
        payment.setInvoiceInternal(this);
    }

    public String getInvoiceDetails() {
        return "Invoice " + invoiceId
                + " | payment=" + getPaymentId()
                + " | tanggal=" + (invoiceDate == null ? "-" : invoiceDate.format(DATE_FORMAT))
                + " | total=" + totalAmount;
    }

    /**
     * Mengekspor invoice ke file temporer CSV/TXT.
     *
     * @throws IllegalArgumentException bila format tidak dikenal (termasuk PDF)
     * @throws IllegalStateException bila file gagal ditulis
     */
    @Override
    public File export(String format) {
        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException("Format ekspor wajib diisi. Gunakan CSV atau TXT.");
        }
        String normalized = format.trim().toUpperCase();
        String content = switch (normalized) {
            case "CSV" -> toCsv();
            case "TXT" -> toText();
            default -> throw new IllegalArgumentException(
                    "Format ekspor tidak dikenal: " + format + ". Gunakan CSV atau TXT.");
        };
        try {
            File file = Files.createTempFile("invoice-" + invoiceId, "." + normalized.toLowerCase()).toFile();
            Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
            return file;
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal menulis file ekspor invoice.", ex);
        }
    }

    private String toCsv() {
        return "invoice_id,payment_id,member_id,tanggal,total\n"
                + csvCell(invoiceId) + "," + csvCell(getPaymentId()) + ","
                + csvCell(payment == null ? "" : payment.getMemberId()) + ","
                + csvCell(invoiceDate == null ? "" : invoiceDate.format(DATE_FORMAT)) + ","
                + totalAmount + "\n";
    }

    private String toText() {
        return "Invoice MuscleLab\n"
                + "invoice_id: " + invoiceId + "\n"
                + "payment_id: " + getPaymentId() + "\n"
                + "member_id: " + (payment == null ? "-" : payment.getMemberId()) + "\n"
                + "tanggal: " + (invoiceDate == null ? "-" : invoiceDate.format(DATE_FORMAT)) + "\n"
                + "total: " + totalAmount + "\n";
    }

    private String csvCell(String value) {
        if (value == null) {
            return "";
        }
        return value.contains(",") || value.contains("\"") || value.contains("\n")
                ? "\"" + value.replace("\"", "\"\"") + "\""
                : value;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getPaymentId() {
        return payment == null ? null : payment.getPaymentId();
    }

    public Payment getPayment() {
        return payment;
    }

    public LocalDateTime getInvoiceDate() {
        return invoiceDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Invoice invoice)) {
            return false;
        }
        return invoiceId != null && invoiceId.equals(invoice.invoiceId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(invoiceId);
    }
}
