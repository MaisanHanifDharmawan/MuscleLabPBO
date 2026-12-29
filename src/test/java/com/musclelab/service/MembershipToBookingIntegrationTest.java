package com.musclelab.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.controller.BookingController;
import com.musclelab.controller.ChatbotController;
import com.musclelab.controller.MembershipController;
import com.musclelab.model.BookingStatus;
import com.musclelab.model.MembershipType;
import com.musclelab.model.AIChatbot;
import com.musclelab.repository.AIChatbotRepository;
import com.musclelab.repository.BookingRepository;
import com.musclelab.repository.InvoiceRepository;
import com.musclelab.repository.MembershipRepository;
import com.musclelab.repository.PaymentRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Uji ujung ke ujung lintas modul (T5.4): member baru tidak bisa booking
 * sebelum membership aktif (adapter ketat Anggota 3) -> pilih paket ->
 * bayar sukses -> membership ACTIVE + invoice -> {@code verify()} true
 * (kontrak check-in Anggota 1) -> booking Anggota 3 berhasil -> chatbot
 * membaca katalog paket asli Anggota 2. Check-in itu sendiri milik
 * Anggota 1 dan belum ada class-nya di repo.
 */
@SpringBootTest
class MembershipToBookingIntegrationTest {

    private static final String MEMBER = "member-e2e";

    @Autowired
    private MembershipController membershipController;

    @Autowired
    private BookingController bookingController;

    @Autowired
    private ChatbotController chatbotController;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private AIChatbotRepository chatbotRepository;

    @BeforeEach
    void clean() {
        cleanAll();
    }

    @AfterEach
    void cleanAfter() {
        cleanAll();
    }

    private void cleanAll() {
        bookingRepository.findByMemberIdOrderBySessionDateDescSessionTimeDesc(MEMBER)
                .forEach(b -> bookingRepository.delete(b));
        paymentRepository.findByMemberIdOrderByPaymentDateDesc(MEMBER)
                .forEach(p -> paymentRepository.delete(p));
        membershipRepository.findByMemberId(MEMBER)
                .ifPresent(m -> membershipRepository.delete(m));
        chatbotRepository.findByMemberIdOrderByCreatedAtDesc(MEMBER)
                .forEach(c -> chatbotRepository.delete(c));
    }

    @Test
    void pilihBayarAktif_laluBookingBerhasil_danChatbotMembacaKatalog() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // 1) Belum punya membership aktif: booking ditolak adapter (ketat).
        BookingResult bookingBefore = bookingController.bookPersonalTrainer(
                MEMBER, "trainer-1", tomorrow, "10:00", null);
        assertThat(bookingBefore.success()).isFalse();
        assertThat(bookingBefore.message()).containsIgnoringCase("tidak aktif");

        // 2) Pilih paket lalu bayar sampai membership aktif + invoice terbuat.
        membershipController.pilihMembership(MEMBER, MembershipType.BASIC);
        PaymentResult paid = membershipController.bayarSekarang(MEMBER, "CARD");
        assertThat(paid.success()).isTrue();
        assertThat(invoiceRepository.findAllByPaymentMemberIdOrderByInvoiceDateDesc(MEMBER))
                .hasSize(1);

        // 3) Kontrak check-in Anggota 1: membership.verify() true saat aktif.
        assertThat(membershipRepository.findByMemberId(MEMBER).orElseThrow().verify()).isTrue();

        // 4) Booking Anggota 3 kini berhasil (adapter membaca membership asli).
        BookingResult bookingAfter = bookingController.bookPersonalTrainer(
                MEMBER, "trainer-1", tomorrow, "10:00", "setelah bayar membership");
        assertThat(bookingAfter.success()).isTrue();
        assertThat(bookingAfter.booking().getStatus()).isEqualTo(BookingStatus.PENDING);

        // 5) Chatbot membaca katalog paket asli Anggota 2.
        AIChatbot session = chatbotController.startSession(MEMBER);
        String answer = chatbotController.chatWithBot(session, "Paket membership apa saja?");
        assertThat(answer).contains("Basic");
        assertThat(answer).contains("Rp200.000");
    }
}
