package com.musclelab.service;

import com.musclelab.model.Payment;
import com.musclelab.model.PaymentStatus;
import com.musclelab.model.Invoice;
import com.musclelab.model.Membership;
import com.musclelab.model.port.CurrentUserProvider;
import com.musclelab.payment.PaymentMethodStrategy;
import com.musclelab.repository.InvoiceRepository;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orkestrasi pembayaran simulasi (T2.3–T2.5, refund T3.4, ekspor T3.5):
 * sukses terverifikasi mengaktifkan/ memperpanjang membership dan membuat
 * invoice; gagal tidak mengubah membership dan tidak membuat invoice;
 * pembayaran SUCCESS bersifat idempoten. Semua cek kepemilikan/peran
 * dilakukan di server dari memberId/principal yang diteruskan pemanggil.
 */
@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final MembershipRepository membershipRepository;
    private final Map<String, PaymentMethodStrategy> strategiesByName;
    private final CurrentUserProvider currentUserProvider;

    public PaymentService(PaymentRepository paymentRepository,
                          InvoiceRepository invoiceRepository,
                          MembershipRepository membershipRepository,
                          List<PaymentMethodStrategy> strategies,
                          CurrentUserProvider currentUserProvider) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.membershipRepository = membershipRepository;
        this.currentUserProvider = currentUserProvider;
        this.strategiesByName = new LinkedHashMap<>();
        for (PaymentMethodStrategy strategy : strategies) {
            strategiesByName.put(strategy.name().toUpperCase(), strategy);
        }
    }

    /** Membuat payment PENDING sebesar harga membership member yang sedang dipilih. */
    public Payment createPayment(String memberId, String paymentMethod) {
        Membership membership = membershipRepository.findByMemberId(memberId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Pilih paket membership terlebih dahulu sebelum membayar."));
        PaymentStrategySelection selection = selectStrategy(paymentMethod);
        Payment payment = new Payment(memberId, membership.getMembershipId(),
                membership.calculatePrice(), selection.name());
        payment.setMembership(membership);
        payment.setStrategy(selection.strategy());
        return paymentRepository.save(payment);
    }

    /** Membuat lalu langsung memproses pembayaran (alur utama halaman Membership). */
    public PaymentResult payNow(String memberId, String paymentMethod) {
        Payment payment = createPayment(memberId, paymentMethod);
        return process(payment.getPaymentId(), memberId);
    }

    /** Memproses payment yang sudah dibuat; idempoten untuk payment SUCCESS. */
    public PaymentResult pay(String paymentId, String memberId) {
        return process(paymentId, memberId);
    }

    private PaymentResult process(String paymentId, String memberId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Pembayaran tidak ditemukan."));
        if (memberId == null || !memberId.equals(payment.getMemberId())) {
            return PaymentResult.failure(payment, "Pembayaran ini bukan milik Anda.");
        }
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return PaymentResult.success(payment, "Pembayaran sudah berhasil sebelumnya.");
        }
        Membership membership = membershipRepository.findById(payment.getMembershipId())
                .orElseThrow(() -> new IllegalStateException("Membership terkait pembayaran tidak ditemukan."));
        payment.setMembership(membership);
        payment.setStrategy(strategyFor(payment.getPaymentMethod()));

        boolean simulatedOk = payment.processPayment();
        if (simulatedOk && payment.verify()) {
            if (membership.isActive()) {
                membership.extendMembership();
            } else {
                membership.activate();
            }
            payment.generateInvoice();
            membershipRepository.save(membership);
            paymentRepository.save(payment);
            return PaymentResult.success(payment,
                    "Pembayaran berhasil. Membership Anda kini aktif.");
        }
        if (simulatedOk) {
            payment.markFailed();
        }
        paymentRepository.save(payment);
        return PaymentResult.failure(payment,
                "Pembayaran gagal. Membership Anda tidak berubah; silakan coba lagi atau ganti metode pembayaran.");
    }

    /**
     * Refund oleh ADMIN (T3.4): payment SUCCESS -> REFUNDED dan membership
     * terkait kembali INACTIVE. Non-admin ditolak (aturan #8).
     */
    public PaymentResult refundPayment(String paymentId) {
        if (!"ADMIN".equals(currentUserProvider.role().orElse(null))) {
            return PaymentResult.failure(null, "Hanya ADMIN yang dapat melakukan refund.");
        }
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Pembayaran tidak ditemukan."));
        if (!payment.refundPayment()) {
            return PaymentResult.failure(payment,
                    "Hanya pembayaran berstatus SUCCESS yang dapat di-refund.");
        }
        membershipRepository.findById(payment.getMembershipId()).ifPresent(membership -> {
            membership.deactivate();
            membershipRepository.save(membership);
        });
        paymentRepository.save(payment);
        return PaymentResult.success(payment, "Refund berhasil. Membership terkait dinonaktifkan.");
    }

    @Transactional(readOnly = true)
    public List<Payment> listMyPayments(String memberId) {
        return paymentRepository.findByMemberIdOrderByPaymentDateDesc(memberId);
    }

    @Transactional(readOnly = true)
    public List<Invoice> listMyInvoices(String memberId) {
        return invoiceRepository.findAllByPaymentMemberIdOrderByInvoiceDateDesc(memberId);
    }

    /** Mengekspor invoice milik member sendiri; invoice member lain diperlakukan tidak ditemukan. */
    @Transactional(readOnly = true)
    public File exportMyInvoice(String invoiceId, String memberId, String format) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .filter(inv -> inv.getPayment() != null
                        && memberId != null
                        && memberId.equals(inv.getPayment().getMemberId()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invoice tidak ditemukan untuk member ini."));
        return invoice.export(format);
    }

    private PaymentMethodStrategy strategyFor(String paymentMethod) {
        return selectStrategy(paymentMethod).strategy();
    }

    private PaymentStrategySelection selectStrategy(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");
        }
        PaymentMethodStrategy strategy = strategiesByName.get(paymentMethod.trim().toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Metode pembayaran tidak dikenal: " + paymentMethod
                    + ". Gunakan BANK_TRANSFER, E_WALLET, atau CARD.");
        }
        return new PaymentStrategySelection(strategy.name(), strategy);
    }

    private record PaymentStrategySelection(String name, PaymentMethodStrategy strategy) {
    }
}
