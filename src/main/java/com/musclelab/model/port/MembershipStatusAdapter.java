package com.musclelab.model.port;

import com.musclelab.service.MembershipService;
import org.springframework.stereotype.Component;

/**
 * Adapter tipis (T1.8): mengimplementasikan port Anggota 3
 * {@link MembershipStatusProvider} dengan memanggil
 * {@link MembershipService#isActive(String)} milik modul ini.
 * Ketat: member tanpa record membership dianggap tidak aktif.
 * Menggantikan {@code StubMembershipStatusProvider} yang sudah dihapus.
 */
@Component
public class MembershipStatusAdapter implements MembershipStatusProvider {

    private final MembershipService membershipService;

    public MembershipStatusAdapter(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @Override
    public boolean isActive(String memberId) {
        return membershipService.isActive(memberId);
    }
}
