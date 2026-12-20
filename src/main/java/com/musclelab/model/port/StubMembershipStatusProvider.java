package com.musclelab.model.port;

import org.springframework.stereotype.Component;

/**
 * Stub sementara (T1.1).
 * TODO(T6.1): ganti dengan implementasi asli Anggota 2 ({@code Membership.isActive()}).
 *
 * <p>Aturan dummy yang disengaja agar mudah diuji/demo: member aktif bila
 * id berawalan {@code "member"}, kecuali {@code "member-inactive"} yang
 * selalu tidak aktif (hook untuk uji penolakan booking).
 */
@Component
public class StubMembershipStatusProvider implements MembershipStatusProvider {

    public static final String INACTIVE_MEMBER_ID = "member-inactive";

    @Override
    public boolean isActive(String memberId) {
        return memberId != null
                && memberId.startsWith("member")
                && !INACTIVE_MEMBER_ID.equals(memberId);
    }
}
