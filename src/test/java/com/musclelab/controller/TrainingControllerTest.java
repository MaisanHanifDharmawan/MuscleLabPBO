package com.musclelab.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.BookingStatus;
import com.musclelab.repository.BookingRepository;
import com.musclelab.service.BookingResult;
import com.musclelab.service.BookingService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TrainingControllerTest {

    @Autowired
    private TrainingController trainingController;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void clean() {
        bookingRepository.deleteAll();
    }

    @Test
    void confirmTrainingSession_ownPendingBooking_becomesConfirmed() {
        BookingResult created = bookingService.createBooking(
                "member-1", "trainer-1", LocalDate.now().plusDays(1), "10:00", null);
        String bookingId = created.booking().getBookingId();

        assertThat(trainingController.viewTrainingSchedule("trainer-1"))
                .extracting(b -> b.getBookingId())
                .containsExactly(bookingId);

        BookingResult confirmed = trainingController.confirmTrainingSession(bookingId, "trainer-1");

        assertThat(confirmed.success()).isTrue();
        assertThat(bookingRepository.findById(bookingId).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.CONFIRMED);
        // Member melihat perubahan status lewat riwayatnya sendiri.
        assertThat(bookingService.viewBookingHistory("member-1").get(0).getStatus())
                .isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void confirmTrainingSession_otherTrainersBooking_isRejected() {
        BookingResult created = bookingService.createBooking(
                "member-1", "trainer-1", LocalDate.now().plusDays(1), "10:00", null);

        BookingResult result = trainingController.confirmTrainingSession(
                created.booking().getBookingId(), "trainer-2");

        assertThat(result.success()).isFalse();
        assertThat(bookingRepository.findById(created.booking().getBookingId()).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.PENDING);
    }
}
