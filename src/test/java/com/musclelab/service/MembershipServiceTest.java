package com.musclelab.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.Membership;
import com.musclelab.model.MembershipStatus;
import com.musclelab.model.MembershipType;
import com.musclelab.model.port.MembershipStatusProvider;
import com.musclelab.model.port.MembershipStatusAdapter;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import java.lang.reflect.Field;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MembershipServiceTest {

    private static final String[] TEST_MEMBERS = {"member-uji", "member-baru", "member-lama"};

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private MembershipStatusProvider membershipStatusProvider;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @BeforeEach
    void clean() {
        cleanMembers(TEST_MEMBERS);
    }

    @AfterEach
    void cleanAfter() {
        cleanMembers(TEST_MEMBERS);
    }

    private void cleanMembers(String... memberIds) {
        for (String memberId : memberIds) {
            paymentRepository.findByMemberIdOrderByPaymentDateDesc(memberId)
                    .forEach(p -> paymentRepository.delete(p));
            membershipRepository.findByMemberId(memberId)
                    .ifPresent(m -> membershipRepository.delete(m));
        }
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
    void isActive_seededDemoMember_isTrue_unknownMember_isFalse() {
        // Seed demo (DemoMembershipSeeder) membuat member-1 ACTIVE; jangan dihapus test lain.
        assertThat(membershipService.isActive("member-1")).isTrue();
        assertThat(membershipStatusProvider.isActive("member-1")).isTrue();
        assertThat(membershipService.isActive("member-hantu")).isFalse();
        assertThat(membershipStatusProvider.isActive("member-inactive")).isFalse();
    }

    @Test
    void adapterBean_isTheRealAdapterNotTheOldStub() {
        assertThat(membershipStatusProvider).isInstanceOf(MembershipStatusAdapter.class);
    }

    @Test
    void pilihMembership_newMember_createsInactiveSnapshotFromCatalog() {
        MembershipChoice choice = membershipService.pilihMembership("member-baru", MembershipType.PREMIUM);

        assertThat(choice.renewal()).isFalse();
        Membership membership = choice.membership();
        assertThat(membership.getStatus()).isEqualTo(MembershipStatus.INACTIVE);
        assertThat(membership.getHarga()).isEqualTo(500_000.0);
        assertThat(membership.getDurasi()).isEqualTo(12);
        assertThat(membership.calculatePrice()).isEqualTo(6_000_000.0);
        assertThat(membershipService.isActive("member-baru")).isFalse();
    }

    @Test
    void pilihMembership_inactiveExisting_changesPlanSnapshot() {
        membershipService.pilihMembership("member-baru", MembershipType.BASIC);

        MembershipChoice choice = membershipService.pilihMembership("member-baru", MembershipType.STANDARD);

        assertThat(choice.renewal()).isFalse();
        assertThat(choice.membership().getTipeMembership()).isEqualTo(MembershipType.STANDARD);
        assertThat(membershipRepository.findByMemberId("member-baru")).isPresent();
    }

    @Test
    void pilihMembership_activeExisting_returnsRenewalWithoutChangingSnapshot() {
        MembershipChoice created = membershipService.pilihMembership("member-baru", MembershipType.BASIC);
        Membership membership = created.membership();
        membership.activate();
        membershipRepository.save(membership);

        MembershipChoice choice = membershipService.pilihMembership("member-baru", MembershipType.PREMIUM);

        assertThat(choice.renewal()).isTrue();
        assertThat(choice.membership().getTipeMembership()).isEqualTo(MembershipType.BASIC);
    }

    @Test
    void isActive_expiredMembership_isFalse() {
        Membership membership = new Membership("member-lama", MembershipType.BASIC, 200_000, 1, java.util.List.of());
        membership.activate();
        setField(membership, "tanggalBerakhir", LocalDate.now().minusDays(1));
        membershipRepository.save(membership);

        assertThat(membershipService.isActive("member-lama")).isFalse();
        assertThat(membershipStatusProvider.isActive("member-lama")).isFalse();
    }

    @Test
    void listPlans_containsAllTypesWithPrices() {
        assertThat(membershipService.listPlans())
                .extracting(MembershipPlan::tipe)
                .containsExactly(MembershipType.BASIC, MembershipType.STANDARD, MembershipType.PREMIUM);
    }
}
