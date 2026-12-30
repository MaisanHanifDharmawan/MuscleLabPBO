package com.musclelab.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CheckInRecordTest {

    private Member member() {
        Member m = new Member("member-9", "Budi", "budi", "budi@mail.com", "081234567890");
        m.setPassword("hash");
        return m;
    }

    private Membership membership() {
        return new Membership("member-9", MembershipType.STANDARD, 100000, 1, List.of("Gym"));
    }

    @Test
    void dicatatSaatMembershipAktif() {
        Membership ms = membership();
        ms.activate();

        CheckInRecord r = member().checkInGym(ms);

        assertTrue(r.isVerificationStatus());
        assertNotNull(r.getCheckInDate());
        assertNotNull(r.getCheckInTime());
    }

    @Test
    void ditolakTanpaMembership() {
        assertFalse(member().checkInGym(null).isVerificationStatus());
    }

    @Test
    void ditolakSaatMembershipBelumAktif() {
        assertFalse(member().checkInGym(membership()).isVerificationStatus());
    }

    @Test
    void ditolakSaatMembershipDinonaktifkan() {
        Membership ms = membership();
        ms.activate();
        ms.deactivate();

        assertFalse(member().checkInGym(ms).isVerificationStatus());
    }

    @Test
    void memberDanTrainerDemoMemakaiIdBisnisEksplisit() {
        PersonalTrainer t = new PersonalTrainer("trainer-1", "Adi", "Kekuatan", "trainer-1", "t1@mail.com", "081200000002");
        assertTrue(t.getTrainerId().equals("trainer-1"));
        assertTrue(member().getMemberId().equals("member-9"));
    }
}
