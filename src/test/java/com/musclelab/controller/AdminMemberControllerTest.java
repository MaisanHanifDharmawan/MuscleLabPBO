package com.musclelab.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.musclelab.model.MembershipType;
import com.musclelab.model.port.MemberInfo;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import com.musclelab.service.MembershipService;
import com.musclelab.service.PaymentResult;
import com.musclelab.service.PaymentService;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@SpringBootTest
class AdminMemberControllerTest {

    @Autowired
    private AdminMemberController adminMemberController;

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @BeforeEach
    void clean() {
        cleanPayments();
    }

    @AfterEach
    void cleanAfter() {
        SecurityContextHolder.clearContext();
        cleanPayments();
    }

    private void cleanPayments() {
        paymentRepository.findByMemberIdOrderByPaymentDateDesc("member-refund")
                .forEach(p -> paymentRepository.delete(p));
        membershipRepository.findByMemberId("member-refund")
                .ifPresent(m -> membershipRepository.delete(m));
    }

    private void authenticate(String username, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    @Test
    void viewAllMembers_admin_canSearchAndFilter() {
        authenticate("admin-1", "ADMIN");

        // member-1 ter-seed membership STANDARD ACTIVE oleh DemoMembershipSeeder.
        assertThat(adminMemberController.viewAllMembers("member satu", null, null))
                .extracting(s -> s.member().getMemberId())
                .contains("member-1");
        assertThat(adminMemberController.viewAllMembers(null, MembershipType.STANDARD, "ACTIVE"))
                .extracting(s -> s.member().getMemberId())
                .contains("member-1");
    }

    @Test
    void viewAllMembers_nonAdmin_isRejected() {
        authenticate("member-1", "MEMBER");

        assertThatThrownBy(() -> adminMemberController.viewAllMembers(null, null, null))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void manageDataMember_tambahUbahHapusNonaktifkan() {
        authenticate("admin-1", "ADMIN");

        MemberInfo saved = adminMemberController.manageDataMember("TAMBAH",
                new MemberInfo("member-admin-uji", "Member Uji Admin", "adminuji@musclelab.id", "0899", true));
        assertThat(saved.getMemberId()).isEqualTo("member-admin-uji");

        MemberInfo updated = adminMemberController.manageDataMember("UBAH",
                new MemberInfo("member-admin-uji", "Member Uji Baru", "adminuji@musclelab.id", "0898", true));
        assertThat(updated.getName()).isEqualTo("Member Uji Baru");

        MemberInfo deactivated = adminMemberController.manageDataMember("HAPUS",
                new MemberInfo("member-admin-uji", null, null, null, true));
        assertThat(deactivated.isAktif()).isFalse();
    }

    @Test
    void manageDataMember_duplicateEmail_isRejected() {
        authenticate("admin-1", "ADMIN");

        assertThatThrownBy(() -> adminMemberController.manageDataMember("TAMBAH",
                new MemberInfo("member-duplikat", "Duplikat", "member1@musclelab.id", "081", true)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sudah terdaftar");
    }

    @Test
    void manageDataMember_nonAdmin_isRejected() {
        authenticate("member-1", "MEMBER");

        assertThatThrownBy(() -> adminMemberController.manageDataMember("TAMBAH",
                new MemberInfo("member-x", "X", "x@musclelab.id", "081", true)))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void refundPayment_viaAdminController_adminSucceedsMemberRejected() {
        membershipService.pilihMembership("member-refund", MembershipType.BASIC);
        PaymentResult paid = paymentService.payNow("member-refund", "CARD");
        assertThat(paid.success()).isTrue();

        authenticate("member-refund", "MEMBER");
        assertThat(adminMemberController.refundPayment(paid.payment().getPaymentId()).success()).isFalse();

        authenticate("admin-1", "ADMIN");
        PaymentResult refunded = adminMemberController.refundPayment(paid.payment().getPaymentId());
        assertThat(refunded.success()).isTrue();
        assertThat(membershipService.isActive("member-refund")).isFalse();
    }
}
