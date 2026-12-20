package com.musclelab.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.BookingStatus;
import com.musclelab.repository.BookingRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void clean() {
        bookingRepository.deleteAll();
    }

    private LocalDate tomorrow() {
        return LocalDate.now().plusDays(1);
    }

    @Test
    void createBooking_validMemberTrainerAndSlot_savesAsPending() {
        BookingResult result = bookingService.createBooking(
                "member-1", "trainer-1", tomorrow(), "10:00", "fokus otot kaki");

        assertThat(result.success()).isTrue();
        assertThat(result.booking()).isNotNull();
        assertThat(result.booking().getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void createBooking_inactiveMembership_isRejectedAndNotSaved() {
        BookingResult result = bookingService.createBooking(
                "member-inactive", "trainer-1", tomorrow(), "10:00", null);

        assertThat(result.success()).isFalse();
        assertThat(result.message()).containsIgnoringCase("tidak aktif");
        assertThat(bookingRepository.count()).isZero();
    }

    @Test
    void createBooking_trainerUnavailable_isRejectedWithAlternativeSlots() {
        // Stub: trainer-2 tidak tersedia pukul 10:00.
        BookingResult result = bookingService.createBooking(
                "member-1", "trainer-2", tomorrow(), "10:00", null);

        assertThat(result.success()).isFalse();
        assertThat(bookingRepository.count()).isZero();
        assertThat(result.alternativeSlots()).hasSize(3);
        assertThat(result.alternativeSlots().stream().map(s -> s.time()).toList())
                .doesNotContain("10:00");
    }

    @Test
    void createBooking_conflictingActiveSlot_secondBookingIsRejected() {
        bookingService.createBooking("member-1", "trainer-1", tomorrow(), "10:00", null);

        BookingResult second = bookingService.createBooking(
                "member-2", "trainer-1", tomorrow(), "10:00", null);

        assertThat(second.success()).isFalse();
        assertThat(second.message()).containsIgnoringCase("bentrok");
        assertThat(second.alternativeSlots()).isNotEmpty();
        assertThat(bookingRepository.count()).isEqualTo(1);
    }

    @Test
    void createBooking_pastDate_isRejected() {
        BookingResult result = bookingService.createBooking(
                "member-1", "trainer-1", LocalDate.now().minusDays(1), "10:00", null);

        assertThat(result.success()).isFalse();
        assertThat(bookingRepository.count()).isZero();
    }

    @Test
    void cancelBooking_byOwner_succeedsAndFreesTheSlot() {
        BookingResult created = bookingService.createBooking(
                "member-1", "trainer-1", tomorrow(), "10:00", null);
        String bookingId = created.booking().getBookingId();

        BookingResult cancelled = bookingService.cancelBooking(bookingId, "member-1");

        assertThat(cancelled.success()).isTrue();
        assertThat(bookingRepository.findById(bookingId).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.CANCELLED);

        BookingResult rebooked = bookingService.createBooking(
                "member-2", "trainer-1", tomorrow(), "10:00", null);
        assertThat(rebooked.success()).isTrue();
    }

    @Test
    void cancelBooking_byOtherMember_isRejected() {
        BookingResult created = bookingService.createBooking(
                "member-1", "trainer-1", tomorrow(), "10:00", null);

        BookingResult result = bookingService.cancelBooking(
                created.booking().getBookingId(), "member-2");

        assertThat(result.success()).isFalse();
        assertThat(bookingRepository.findById(created.booking().getBookingId()).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void rescheduleBooking_toAvailableSlot_succeeds_toUnavailableSlot_isRejectedWithAlternatives() {
        BookingResult created = bookingService.createBooking(
                "member-1", "trainer-2", tomorrow(), "09:00", null);
        String bookingId = created.booking().getBookingId();

        BookingResult unavailable = bookingService.rescheduleBooking(
                bookingId, "member-1", tomorrow(), "10:00");
        assertThat(unavailable.success()).isFalse();
        assertThat(unavailable.alternativeSlots()).isNotEmpty();

        BookingResult moved = bookingService.rescheduleBooking(
                bookingId, "member-1", tomorrow(), "14:00");
        assertThat(moved.success()).isTrue();
        assertThat(bookingRepository.findById(bookingId).orElseThrow().getSessionTime())
                .isEqualTo("14:00");
    }

    @Test
    void confirmBooking_byOwningTrainer_succeeds_otherTrainerAndNonPendingAreRejected() {
        BookingResult created = bookingService.createBooking(
                "member-1", "trainer-1", tomorrow(), "10:00", null);
        String bookingId = created.booking().getBookingId();

        BookingResult byOther = bookingService.confirmBooking(bookingId, "trainer-2");
        assertThat(byOther.success()).isFalse();
        assertThat(bookingRepository.findById(bookingId).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.PENDING);

        BookingResult confirmed = bookingService.confirmBooking(bookingId, "trainer-1");
        assertThat(confirmed.success()).isTrue();
        assertThat(confirmed.booking().getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        BookingResult again = bookingService.confirmBooking(bookingId, "trainer-1");
        assertThat(again.success()).isFalse();
    }

    @Test
    void viewBookingHistory_showsConfirmedStatusToMember() {
        BookingResult created = bookingService.createBooking(
                "member-1", "trainer-1", tomorrow(), "10:00", null);
        bookingService.confirmBooking(created.booking().getBookingId(), "trainer-1");

        assertThat(bookingService.viewBookingHistory("member-1"))
                .extracting(b -> b.getStatus())
                .containsExactly(BookingStatus.CONFIRMED);
        assertThat(bookingService.viewBookingHistory("member-2")).isEmpty();
    }

    @Test
    void viewTrainingSchedule_containsOnlyOwnActiveBookings() {
        bookingService.createBooking("member-1", "trainer-1", tomorrow(), "10:00", null);
        bookingService.createBooking("member-1", "trainer-2", tomorrow(), "11:00", null);

        assertThat(bookingService.viewTrainingSchedule("trainer-1")).hasSize(1);
        assertThat(bookingService.viewTrainingSchedule("trainer-1").get(0).getTrainerId())
                .isEqualTo("trainer-1");
        assertThat(bookingService.viewTrainingSchedule("trainer-2")).hasSize(1);
    }
}
