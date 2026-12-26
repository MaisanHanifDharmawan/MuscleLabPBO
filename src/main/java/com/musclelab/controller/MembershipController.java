package com.musclelab.controller;

import com.musclelab.model.Invoice;
import com.musclelab.model.Membership;
import com.musclelab.model.MembershipType;
import com.musclelab.model.Payment;
import com.musclelab.service.MembershipChoice;
import com.musclelab.service.MembershipPlan;
import com.musclelab.service.MembershipService;
import com.musclelab.service.PaymentResult;
import com.musclelab.service.PaymentService;
import java.io.File;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Controller alur membership & pembayaran member (T2.6).
 *
 * <p>Class {@code Member} milik Anggota 1 belum ada di repo, sehingga
 * {@code Member.pilihMembership(tipe)} diimplementasikan sebagai facade di
 * sini (deviasi dicatat di AGENTS2.md §10). Semua pengecekan kepemilikan
 * dilakukan ulang di {@link PaymentService} dari memberId yang diteruskan.
 * TODO(T5.1): pindahkan facade ke {@code Member} asli saat tersedia.
 */
@Component
public class MembershipController {

    private final MembershipService membershipService;
    private final PaymentService paymentService;

    public MembershipController(MembershipService membershipService, PaymentService paymentService) {
        this.membershipService = membershipService;
        this.paymentService = paymentService;
    }

    /** Daftar paket dari katalog (baca-saja). */
    public List<MembershipPlan> listPlans() {
        return membershipService.listPlans();
    }

    /** {@code Member.pilihMembership(tipe)} — buat/perbarui membership INACTIVE, atau jalur perpanjangan bila sudah aktif. */
    public MembershipChoice pilihMembership(String memberId, MembershipType tipe) {
        return membershipService.pilihMembership(memberId, tipe);
    }

    /** Membuat payment dari membership terpilih lalu langsung memprosesnya. */
    public PaymentResult bayarSekarang(String memberId, String paymentMethod) {
        return paymentService.payNow(memberId, paymentMethod);
    }

    /** Memproses payment yang sudah dibuat sebelumnya (idempoten bila sudah SUCCESS). */
    public PaymentResult prosesPembayaran(String paymentId, String memberId) {
        return paymentService.pay(paymentId, memberId);
    }

    public Optional<Membership> getMembershipSaya(String memberId) {
        return membershipService.getByMemberId(memberId);
    }

    public List<Payment> riwayatPembayaran(String memberId) {
        return paymentService.listMyPayments(memberId);
    }

    public List<Invoice> riwayatInvoice(String memberId) {
        return paymentService.listMyInvoices(memberId);
    }

    /** Mengekspor invoice milik member sendiri ke file CSV/TXT. */
    public File eksporInvoice(String invoiceId, String memberId, String format) {
        return paymentService.exportMyInvoice(invoiceId, memberId, format);
    }
}
