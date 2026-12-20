package com.musclelab.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.BookingStatus;
import com.musclelab.repository.BookingRepository;
import com.musclelab.service.BookingResult;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BookingControllerTest {

    @Autowired
    private BookingController bookingController;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void clean() {
        bookingRepository.deleteAll();
    }

    @Test
    void chooseTrainer_listsTrainersFromDirectory() {
        assertThat(bookingController.chooseTrainer())
                .extracting(t -> t.trainerId())
                .contains("trainer-1", "trainer-2", "trainer-3");
    }

    @Test
    void bookPersonalTrainer_createsPendingBooking_visibleInHistory() {
        BookingResult result = bookingController.bookPersonalTrainer(
                "member-1", "trainer-1", LocalDate.now().plusDays(1), "10:00", "latihan perdana");

        assertThat(result.success()).isTrue();
        assertThat(result.booking().getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(bookingController.viewBookingHistory("member-1"))
                .extracting(b -> b.getBookingId())
                .containsExactly(result.booking().getBookingId());
    }

    @Test
    void bookPersonalTrainer_inactiveMembership_isRejected() {
        BookingResult result = bookingController.bookPersonalTrainer(
                "member-inactive", "trainer-1", LocalDate.now().plusDays(1), "10:00", null);

        assertThat(result.success()).isFalse();
        assertThat(bookingRepository.count()).isZero();
    }
}
