package com.musclelab.service;

import com.musclelab.model.Membership;
import com.musclelab.model.MembershipType;
import com.musclelab.repository.MembershipRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Layanan membership (T1.8): kontrak publik {@link #isActive(String)}
 * dipakai check-in Anggota 1 dan booking Anggota 3 (lewat adapter port
 * {@code MembershipStatusProvider}), plus katalog paket baca-saja.
 */
@Service
@Transactional
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final MembershipCatalog membershipCatalog;

    public MembershipService(MembershipRepository membershipRepository, MembershipCatalog membershipCatalog) {
        this.membershipRepository = membershipRepository;
        this.membershipCatalog = membershipCatalog;
    }

    /** True hanya bila ada membership, status ACTIVE, dan belum lewat tanggalBerakhir (aturan #10). */
    @Transactional(readOnly = true)
    public boolean isActive(String memberId) {
        if (memberId == null) {
            return false;
        }
        return membershipRepository.findByMemberId(memberId)
                .map(Membership::isActive)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<Membership> getByMemberId(String memberId) {
        return membershipRepository.findByMemberId(memberId);
    }

    @Transactional(readOnly = true)
    public List<MembershipPlan> listPlans() {
        return membershipCatalog.listPlans();
    }

    /**
     * Implementasi {@code Member.pilihMembership(tipe)} (T2.2): buat membership
     * {@code INACTIVE} dari snapshot paket; bila sudah ada yang belum aktif,
     * ganti snapshot paketnya; bila sudah aktif, kembalikan sebagai jalur
     * perpanjangan ({@code renewal=true}) tanpa mengubah paket berjalan.
     */
    public MembershipChoice pilihMembership(String memberId, MembershipType tipe) {
        MembershipPlan plan = membershipCatalog.findByType(tipe)
                .orElseThrow(() -> new IllegalArgumentException("Tipe membership tidak dikenal: " + tipe));

        Optional<Membership> existing = membershipRepository.findByMemberId(memberId);
        if (existing.isEmpty()) {
            Membership created = new Membership(memberId, plan.tipe(), plan.hargaPerBulan(),
                    plan.durasiBulan(), plan.benefits());
            membershipRepository.save(created);
            return new MembershipChoice(created, false);
        }
        Membership membership = existing.get();
        if (membership.isActive()) {
            return new MembershipChoice(membership, true);
        }
        membership.ubahPaket(plan.tipe(), plan.hargaPerBulan(), plan.durasiBulan(), plan.benefits());
        membershipRepository.save(membership);
        return new MembershipChoice(membership, false);
    }

    /** Menonaktifkan membership member (dipakai alur refund admin). */
    public void deactivateByMemberId(String memberId) {
        membershipRepository.findByMemberId(memberId).ifPresent(membership -> {
            membership.deactivate();
            membershipRepository.save(membership);
        });
    }
}
