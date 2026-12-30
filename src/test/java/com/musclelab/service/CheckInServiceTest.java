package com.musclelab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.musclelab.model.CheckInRecord;
import com.musclelab.model.Member;
import com.musclelab.model.Membership;
import com.musclelab.model.MembershipType;
import com.musclelab.repository.CheckInRecordRepository;
import com.musclelab.repository.MemberRepository;
import com.musclelab.repository.MembershipRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CheckInServiceTest {

    @Autowired
    private CheckInService checkInService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private CheckInRecordRepository checkInRecordRepository;

    private Member buatMember(String kode) {
        Member m = new Member(kode, "Budi", "u-" + kode, kode + "@mail.com", "081234567890");
        m.setPassword("hash");
        return memberRepository.save(m);
    }

    private Membership buatMembership(String memberId, boolean aktif) {
        Membership ms = new Membership(memberId, MembershipType.STANDARD, 100000, 1, List.of("Gym"));
        if (aktif) {
            ms.activate();
        }
        return membershipRepository.save(ms);
    }

    @Test
    void checkInDiterimaSaatMembershipAktif() {
        buatMember("uji-1");
        buatMembership("uji-1", true);

        CheckInRecord r = checkInService.checkIn("uji-1");

        assertTrue(r.isVerificationStatus());
        assertEquals(1, checkInService.riwayat("uji-1").size());
    }

    @Test
    void checkInDitolakTanpaMembership() {
        buatMember("uji-2");
        long sebelum = checkInRecordRepository.count();

        assertThrows(IllegalStateException.class, () -> checkInService.checkIn("uji-2"));
        assertEquals(sebelum, checkInRecordRepository.count());
    }

    @Test
    void checkInDitolakSaatMembershipBelumAktif() {
        buatMember("uji-3");
        buatMembership("uji-3", false);

        assertThrows(IllegalStateException.class, () -> checkInService.checkIn("uji-3"));
        assertTrue(checkInService.riwayat("uji-3").isEmpty());
    }

    @Test
    void checkInDitolakUntukMemberTidakDikenal() {
        assertThrows(IllegalArgumentException.class, () -> checkInService.checkIn("tidak-ada"));
    }
}
