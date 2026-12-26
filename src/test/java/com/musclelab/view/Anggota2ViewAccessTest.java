package com.musclelab.view;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;

/** RBAC level view modul Anggota 2 (T5.2): halaman membership khusus MEMBER, kelola member khusus ADMIN. */
class Anggota2ViewAccessTest {

    @Test
    void membershipView_isMemberOnly() {
        assertThat(MembershipView.class.getAnnotation(RolesAllowed.class).value())
                .containsExactly("MEMBER");
    }

    @Test
    void memberManagementView_isAdminOnly() {
        assertThat(MemberManagementView.class.getAnnotation(RolesAllowed.class).value())
                .containsExactly("ADMIN");
    }
}
