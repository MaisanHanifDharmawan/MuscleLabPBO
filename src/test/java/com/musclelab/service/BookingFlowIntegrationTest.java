package com.musclelab.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.controller.BookingController;
import com.musclelab.controller.ChatbotController;
import com.musclelab.controller.TrainingController;
import com.musclelab.model.AIChatbot;
import com.musclelab.model.BookingStatus;
import com.musclelab.repository.AIChatbotRepository;
import com.musclelab.repository.BookingRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Uji alur ujung ke ujung modul (T6.4) pada level controller/service:
 * member booking (PENDING) -> trainer melihat jadwal -> trainer pemilik
 * mengonfirmasi (trainer lain ditolak) -> member melihat CONFIRMED di
 * riwayat -> chatbot menjawab tanpa mengubah booking.
 * Login per peran terverifikasi terpisah di SecurityConfigTest;
 * ownership di sini diteruskan seperti principal dari SecurityContext.
 */
@SpringBootTest
class BookingFlowIntegrationTest {

    @Autowired
    private BookingController bookingController;

    @Autowired
    private TrainingController trainingController;

    @Autowired
    private ChatbotController chatbotController;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private AIChatbotRepository chatbotRepository;

    @BeforeEach
    void clean() {
        chatbotRepository.deleteAll();
        bookingRepository.deleteAll();
    }

    @Test
    void memberBooksTrainerConfirmsMemberSeesConfirmed() {
        // 1) Member memilih trainer dan membuat booking (status PENDING).
        BookingResult created = bookingController.bookPersonalTrainer(
                "member-1", "trainer-1", LocalDate.now().plusDays(1), "10:00", "sesi perdana");
        assertThat(created.success()).isTrue();
        assertThat(created.booking().getStatus()).isEqualTo(BookingStatus.PENDING);
        String bookingId = created.booking().getBookingId();

        // 2) Trainer lain tidak dapat melihat/mengonfirmasi booking ini.
        assertThat(trainingController.viewTrainingSchedule("trainer-2")).isEmpty();
        assertThat(trainingController.confirmTrainingSession(bookingId, "trainer-2").success()).isFalse();

        // 3) Trainer pemilik melihat jadwalnya lalu mengonfirmasi.
        assertThat(trainingController.viewTrainingSchedule("trainer-1"))
                .extracting(b -> b.getBookingId())
                .containsExactly(bookingId);
        assertThat(trainingController.confirmTrainingSession(bookingId, "trainer-1").success()).isTrue();

        // 4) Member melihat status CONFIRMED di riwayat bookingnya.
        assertThat(bookingController.viewBookingHistory("member-1").get(0).getStatus())
                .isEqualTo(BookingStatus.CONFIRMED);

        // 5) Chatbot menjawab info gym dan tidak mengubah booking apa pun.
        AIChatbot session = chatbotController.startSession("member-1");
        String answer = chatbotController.chatWithBot(session, "Batalkan booking saya");
        assertThat(answer).isEqualTo(AIChatbot.CHANGE_DATA_REFUSAL);
        assertThat(bookingRepository.findById(bookingId).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.CONFIRMED);
    }
}
