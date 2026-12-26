package com.musclelab.controller;

import com.musclelab.model.Membership;
import com.musclelab.model.MembershipType;
import com.musclelab.model.Payment;
import com.musclelab.model.port.CurrentUserProvider;
import com.musclelab.model.port.MemberDirectory;
import com.musclelab.model.port.MemberInfo;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import com.musclelab.service.PaymentResult;
import com.musclelab.service.PaymentService;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Controller kelola data member oleh admin (T3.6).
 *
 * <p>Class {@code Admin}/{@code Member} milik Anggota 1 belum ada di repo,
 * sehingga {@code Admin.manageDataMember(...)}/{@code Admin.viewAllMembers()}
 * diimplementasikan sebagai facade di sini di atas port
 * {@link MemberDirectory} (deviasi dicatat di AGENTS2.md §10).
 * TODO(T5.1): pindahkan ke {@code Admin} asli saat tersedia.
 * Semua method memeriksa peran ADMIN lagi di server (aturan #8);
 * password tidak pernah menjadi bagian data yang dikelola di sini (#9).
 */
@Component
public class AdminMemberController {

    private final MemberDirectory memberDirectory;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final CurrentUserProvider currentUserProvider;

    public AdminMemberController(MemberDirectory memberDirectory,
                                 MembershipRepository membershipRepository,
                                 PaymentRepository paymentRepository,
                                 PaymentService paymentService,
                                 CurrentUserProvider currentUserProvider) {
        this.memberDirectory = memberDirectory;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
        this.currentUserProvider = currentUserProvider;
    }

    /** Ringkasan satu member beserta status keanggotaannya untuk tabel admin. */
    public record MemberSummary(MemberInfo member, MembershipType tipe, String statusMembership,
                                boolean membershipActive) {
    }

    /**
     * {@code Admin.viewAllMembers()} dengan pencarian nama/email/id dan
     * filter tipe/status membership (T3.2). Parameter null/kosong = tanpa filter.
     */
    public List<MemberSummary> viewAllMembers(String search, MembershipType tipeFilter, String statusFilter) {
        requireAdmin();
        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return memberDirectory.findAll().stream()
                .filter(m -> query.isEmpty()
                        || m.getMemberId().toLowerCase(Locale.ROOT).contains(query)
                        || m.getName().toLowerCase(Locale.ROOT).contains(query)
                        || m.getEmail().toLowerCase(Locale.ROOT).contains(query))
                .map(this::summarize)
                .filter(s -> tipeFilter == null || s.tipe() == tipeFilter)
                .filter(s -> statusFilter == null || statusFilter.isBlank()
                        || statusFilter.equalsIgnoreCase(s.statusMembership()))
                .toList();
    }

    /**
     * {@code Admin.manageDataMember(aksi, member)} (T3.1):
     * {@code TAMBAH}/{@code UBAH} menyimpan data profil (email unik),
     * {@code HAPUS} menonaktifkan member dan membership-nya (soft delete, §7.2).
     */
    public MemberInfo manageDataMember(String aksi, MemberInfo member) {
        requireAdmin();
        if (aksi == null || aksi.isBlank() || member == null) {
            throw new IllegalArgumentException("Aksi dan data member wajib diisi.");
        }
        return switch (aksi.trim().toUpperCase(Locale.ROOT)) {
            case "TAMBAH" -> tambah(member);
            case "UBAH" -> ubah(member);
            case "HAPUS", "NONAKTIFKAN" -> hapus(member);
            default -> throw new IllegalArgumentException(
                    "Aksi tidak dikenal: " + aksi + ". Gunakan TAMBAH, UBAH, atau HAPUS.");
        };
    }

    /** Refund pembayaran (T3.4); pemeriksaan peran ADMIN ada di PaymentService. */
    public PaymentResult refundPayment(String paymentId) {
        return paymentService.refundPayment(paymentId);
    }

    /** Semua pembayaran untuk tabel refund admin. */
    public List<Payment> listAllPayments() {
        requireAdmin();
        return paymentRepository.findAllByOrderByPaymentDateDesc();
    }

    private MemberSummary summarize(MemberInfo member) {
        OptionalMembership found = OptionalMembership.of(
                membershipRepository.findByMemberId(member.getMemberId()));
        return new MemberSummary(member, found.tipe(), found.displayStatus(), found.active());
    }

    private MemberInfo tambah(MemberInfo member) {
        validateMemberFields(member, true);
        if (memberDirectory.findById(member.getMemberId()).isPresent()) {
            throw new IllegalArgumentException("ID member sudah terdaftar: " + member.getMemberId());
        }
        if (memberDirectory.emailExists(member.getEmail(), null)) {
            throw new IllegalArgumentException("Email sudah terdaftar: " + member.getEmail());
        }
        member.setAktif(true);
        return memberDirectory.save(member);
    }

    private MemberInfo ubah(MemberInfo member) {
        validateMemberFields(member, true);
        memberDirectory.findById(member.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Member tidak ditemukan: " + member.getMemberId()));
        if (memberDirectory.emailExists(member.getEmail(), member.getMemberId())) {
            throw new IllegalArgumentException("Email sudah terdaftar: " + member.getEmail());
        }
        return memberDirectory.save(member);
    }

    private MemberInfo hapus(MemberInfo member) {
        if (member.getMemberId() == null || member.getMemberId().isBlank()) {
            throw new IllegalArgumentException("ID member wajib diisi untuk aksi HAPUS.");
        }
        memberDirectory.findById(member.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Member tidak ditemukan: " + member.getMemberId()));
        memberDirectory.deactivate(member.getMemberId());
        membershipRepository.findByMemberId(member.getMemberId()).ifPresent(membership -> {
            membership.deactivate();
            membershipRepository.save(membership);
        });
        return memberDirectory.findById(member.getMemberId()).orElseThrow();
    }

    private void validateMemberFields(MemberInfo member, boolean requireId) {
        if (requireId && (member.getMemberId() == null || member.getMemberId().isBlank())) {
            throw new IllegalArgumentException("ID member wajib diisi.");
        }
        if (member.getName() == null || member.getName().isBlank()) {
            throw new IllegalArgumentException("Nama member wajib diisi.");
        }
        if (member.getEmail() == null || member.getEmail().isBlank() || !member.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email member tidak valid.");
        }
    }

    private void requireAdmin() {
        if (!"ADMIN".equals(currentUserProvider.role().orElse(null))) {
            throw new SecurityException("Hanya ADMIN yang dapat melakukan aksi ini.");
        }
    }

    /** Pembungkus ringkas hasil lookup membership untuk satu baris tabel. */
    private record OptionalMembership(Membership membership) {

        static OptionalMembership of(java.util.Optional<Membership> found) {
            return new OptionalMembership(found.orElse(null));
        }

        MembershipType tipe() {
            return membership == null ? null : membership.getTipeMembership();
        }

        boolean active() {
            return membership != null && membership.isActive();
        }

        String displayStatus() {
            if (membership == null) {
                return "TANPA_MEMBERSHIP";
            }
            if (membership.getStatus() == com.musclelab.model.MembershipStatus.ACTIVE && !membership.isActive()) {
                return "EXPIRED";
            }
            return membership.getStatus().name();
        }
    }
}
