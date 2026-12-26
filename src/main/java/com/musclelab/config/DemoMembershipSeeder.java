package com.musclelab.config;

import com.musclelab.model.Membership;
import com.musclelab.model.MembershipType;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.service.MembershipCatalog;
import com.musclelab.service.MembershipPlan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Seed membership ACTIVE khusus demo untuk {@code member-1}/{@code member-2}
 * agar alur booking Anggota 3 (yang sekarang memakai adapter ketat) tetap
 * dapat didemokan sebelum alur pilih-paket/bayar dipakai.
 * Dapat dimatikan dengan {@code musclelab.demo.seed-memberships=false}.
 * TODO(T5.1): hapus seed ini begitu data member asli Anggota 1 tersedia
 * dan demo memakai alur pembayaran nyata.
 */
@Component
public class DemoMembershipSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DemoMembershipSeeder.class);

    private final MembershipRepository membershipRepository;
    private final MembershipCatalog membershipCatalog;

    @Value("${musclelab.demo.seed-memberships:true}")
    private boolean seedEnabled;

    public DemoMembershipSeeder(MembershipRepository membershipRepository, MembershipCatalog membershipCatalog) {
        this.membershipRepository = membershipRepository;
        this.membershipCatalog = membershipCatalog;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            return;
        }
        MembershipPlan plan = membershipCatalog.findByType(MembershipType.STANDARD).orElseThrow();
        for (String memberId : new String[]{"member-1", "member-2"}) {
            if (!membershipRepository.existsByMemberId(memberId)) {
                Membership membership = new Membership(memberId, plan.tipe(), plan.hargaPerBulan(),
                        plan.durasiBulan(), plan.benefits());
                membership.activate();
                membershipRepository.save(membership);
                LOG.info("Seed membership demo ACTIVE dibuat untuk {}", memberId);
            }
        }
    }
}
