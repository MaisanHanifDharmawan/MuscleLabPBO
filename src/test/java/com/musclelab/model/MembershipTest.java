package com.musclelab.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class MembershipTest {

    private Membership newMembership(int durasi) {
        return new Membership("member-1", MembershipType.STANDARD, 300_000, durasi,
                List.of("Akses semua fasilitas"));
    }

    private static void setField(Object target, String field, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    @Test
    void calculatePrice_isHargaPerBulanTimesDurasi() {
        assertThat(newMembership(6).calculatePrice()).isEqualTo(1_800_000.0);
        assertThat(newMembership(1).calculatePrice()).isEqualTo(300_000.0);
    }

    @Test
    void newMembership_startsInactiveAndNotActive() {
        Membership membership = newMembership(1);

        assertThat(membership.getStatus()).isEqualTo(MembershipStatus.INACTIVE);
        assertThat(membership.isActive()).isFalse();
        assertThat(membership.verify()).isFalse();
    }

    @Test
    void activate_setsActiveAndEndDateFromTodayPlusDurasi() {
        Membership membership = newMembership(3);

        membership.activate();

        assertThat(membership.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        assertThat(membership.getTanggalMulai()).isEqualTo(LocalDate.now());
        assertThat(membership.getTanggalBerakhir()).isEqualTo(LocalDate.now().plusMonths(3));
        assertThat(membership.isActive()).isTrue();
        assertThat(membership.verify()).isTrue();
    }

    @Test
    void isActive_afterTanggalBerakhir_isFalseEvenWhenStatusActive() {
        Membership membership = newMembership(1);
        membership.activate();
        setField(membership, "tanggalBerakhir", LocalDate.now().minusDays(1));

        assertThat(membership.isActive()).isFalse();
        assertThat(membership.verify()).isFalse();
    }

    @Test
    void extendMembership_whenStillActive_extendsFromTanggalBerakhir() {
        Membership membership = newMembership(2);
        membership.activate();
        LocalDate previousEnd = membership.getTanggalBerakhir();

        membership.extendMembership();

        assertThat(membership.getTanggalBerakhir()).isEqualTo(previousEnd.plusMonths(2));
        assertThat(membership.isActive()).isTrue();
    }

    @Test
    void extendMembership_whenExpired_extendsFromToday() {
        Membership membership = newMembership(2);
        membership.activate();
        setField(membership, "tanggalBerakhir", LocalDate.now().minusDays(10));

        membership.extendMembership();

        assertThat(membership.getTanggalBerakhir()).isEqualTo(LocalDate.now().plusMonths(2));
        assertThat(membership.isActive()).isTrue();
    }

    @Test
    void deactivate_makesMembershipInactive() {
        Membership membership = newMembership(1);
        membership.activate();

        membership.deactivate();

        assertThat(membership.getStatus()).isEqualTo(MembershipStatus.INACTIVE);
        assertThat(membership.isActive()).isFalse();
    }

    @Test
    void getMembershipDetails_containsKeyFields() {
        Membership membership = newMembership(1);
        membership.activate();

        assertThat(membership.getMembershipDetails())
                .contains("member=member-1")
                .contains("tipe=STANDARD")
                .contains("status=ACTIVE");
    }
}
