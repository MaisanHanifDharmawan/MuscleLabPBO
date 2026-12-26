package com.musclelab.model;

import com.musclelab.model.contract.Verifiable;
import com.musclelab.payment.PaymentMethodStrategy;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Pembayaran membership (simulasi, AGENTS2.md 6.2).
 *
 * <p>Tidak ada data kartu/rekening/kredensial pembayaran asli yang diterima
 * atau disimpan di aplikasi ini (aturan #5) — {@code paymentMethod} hanya
 * nama strategi simulasi. Status berubah hanya lewat method aksi.
 *
 * <p>{@link #processPayment()} bersifat idempoten (aturan #6): payment yang
 * sudah {@code SUCCESS} tidak diproses ulang. Strategi simulasi dan referensi
 * membership adalah field transient yang diikat PaymentService sebelum
 * memproses; keduanya tidak tersimpan di tabel.
 */
@Entity
@Table(name = "payments")
public class Payment implements Verifiable {

    private static final double AMOUNT_EPSILON = 0.001;

    @Id
    @Column(name = "payment_id")
    private String paymentId;

    @Column(name = "member_id", nullable = false)
    private String memberId;

    @Column(name = "membership_id", nullable = false)
    private String membershipId;

    @Column(name = "amount", nullable = false)
    private double amount;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    /** Komposisi: invoice hidup mengikuti payment (1 ke 0..1). */
    @OneToOne(mappedBy = "payment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Invoice invoice;

    @Transient
    private PaymentMethodStrategy strategy;

    @Transient
    private Membership membershipRef;

    protected Payment() {
        // untuk JPA
    }

    public Payment(String memberId, String membershipId, double amount, String paymentMethod) {
        this.paymentId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.membershipId = membershipId;
        this.amount = amount;
        this.paymentDate = LocalDateTime.now();
        this.paymentMethod = paymentMethod;
        this.status = PaymentStatus.PENDING;
    }

    /** Mengikat strategi simulasi (dipakai PaymentService sesuai paymentMethod). */
    public void setStrategy(PaymentMethodStrategy strategy) {
        this.strategy = strategy;
    }

    /** Mengikat membership terkait untuk {@link #verify()} dan pembuatan invoice. */
    public void setMembership(Membership membership) {
        this.membershipRef = membership;
    }

    /**
     * Memproses pembayaran lewat strategi simulasi lalu menetapkan status
     * {@code SUCCESS}/{@code FAILED}. Idempoten untuk payment SUCCESS.
     * Tanpa strategi terikat, pembayaran dianggap berhasil bila amount > 0
     * (hanya untuk pemakaian unit sederhana; PaymentService selalu mengikat).
     */
    public boolean processPayment() {
        if (status == PaymentStatus.SUCCESS) {
            return true;
        }
        if (status == PaymentStatus.REFUNDED) {
            return false;
        }
        boolean simulatedOk = strategy == null ? amount > 0 : strategy.simulate(amount);
        this.status = simulatedOk ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        return simulatedOk;
    }

    /** True bila SUCCESS dan amount sama dengan harga membership terkait. */
    @Override
    public boolean verify() {
        if (status != PaymentStatus.SUCCESS) {
            return false;
        }
        return membershipRef == null
                || Math.abs(amount - membershipRef.calculatePrice()) < AMOUNT_EPSILON;
    }

    /**
     * Membuat invoice (komposisi). Hanya untuk payment {@code SUCCESS};
     * bila invoice sudah ada, mengembalikan invoice yang sama.
     *
     * @throws IllegalStateException bila payment belum SUCCESS
     */
    public Invoice generateInvoice() {
        if (status != PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Invoice hanya dapat dibuat untuk pembayaran berstatus SUCCESS.");
        }
        if (invoice != null) {
            return invoice;
        }
        this.invoice = new Invoice(this);
        return this.invoice;
    }

    /** Refund (oleh admin): hanya dari SUCCESS -> REFUNDED. */
    public boolean refundPayment() {
        if (status != PaymentStatus.SUCCESS) {
            return false;
        }
        status = PaymentStatus.REFUNDED;
        return true;
    }

    /** Menandai gagal (dipakai PaymentService bila verifikasi amount gagal setelah simulasi). */
    public void markFailed() {
        if (status == PaymentStatus.PENDING || status == PaymentStatus.SUCCESS) {
            status = PaymentStatus.FAILED;
        }
    }

    void setInvoiceInternal(Invoice invoice) {
        this.invoice = invoice;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMembershipId() {
        return membershipId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Payment payment)) {
            return false;
        }
        return paymentId != null && paymentId.equals(payment.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(paymentId);
    }
}
