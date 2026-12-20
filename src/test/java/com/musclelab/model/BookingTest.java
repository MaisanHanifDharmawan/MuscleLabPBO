package com.musclelab.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BookingTest {

    private Booking newBooking() {
        return new Booking("member-1", "trainer-1", LocalDate.now().plusDays(1), "10:00", "catatan");
    }

    @Test
    void createBooking_assignsIdAndPendingStatus() {
        Booking booking = newBooking();

        boolean created = booking.createBooking();

        assertThat(created).isTrue();
        assertThat(booking.getBookingId()).isNotBlank();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void createBooking_missingRequiredField_returnsFalse() {
        Booking booking = new Booking("", "trainer-1", LocalDate.now().plusDays(1), "10:00", null);

        assertThat(booking.createBooking()).isFalse();
    }

    @Test
    void confirmBooking_fromPending_succeedsOnce() {
        Booking booking = newBooking();
        booking.createBooking();

        assertThat(booking.confirmBooking()).isTrue();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.confirmBooking()).isFalse();
    }

    @Test
    void confirmBooking_byOtherTrainer_isRejected() {
        Booking booking = newBooking();
        booking.createBooking();

        assertThat(booking.confirmBooking("trainer-2")).isFalse();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void confirmBooking_byOwningTrainer_succeeds() {
        Booking booking = newBooking();
        booking.createBooking();

        assertThat(booking.confirmBooking("trainer-1")).isTrue();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void cancelBooking_fromPendingAndConfirmed_succeeds_cancelledIsFinal() {
        Booking pending = newBooking();
        pending.createBooking();
        assertThat(pending.cancelBooking()).isTrue();
        assertThat(pending.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(pending.cancelBooking()).isFalse();
        assertThat(pending.confirmBooking()).isFalse();

        Booking confirmed = newBooking();
        confirmed.createBooking();
        confirmed.confirmBooking();
        assertThat(confirmed.cancelBooking()).isTrue();
        assertThat(confirmed.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void updateStatus_validTransition_applies_invalidTransition_throws() {
        Booking booking = newBooking();
        booking.createBooking();

        booking.updateStatus("confirmed");
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        assertThatThrownBy(() -> booking.updateStatus("PENDING"))
                .isInstanceOf(IllegalStateException.class);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        booking.updateStatus("cancelled");
        assertThatThrownBy(() -> booking.updateStatus("CONFIRMED"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rescheduleBooking_pastDateOrCancelled_isRejected_futureDateSucceeds() {
        Booking booking = newBooking();
        booking.createBooking();

        assertThat(booking.rescheduleBooking(LocalDate.now().minusDays(1))).isFalse();
        assertThat(booking.rescheduleBooking(LocalDate.now().plusDays(3))).isTrue();
        assertThat(booking.getSessionDate()).isEqualTo(LocalDate.now().plusDays(3));

        booking.cancelBooking();
        assertThat(booking.rescheduleBooking(LocalDate.now().plusDays(5))).isFalse();
    }

    @Test
    void getBookingDetails_containsKeyFields() {
        Booking booking = newBooking();
        booking.createBooking();

        assertThat(booking.getBookingDetails())
                .contains("member=member-1")
                .contains("trainer=trainer-1")
                .contains("status=PENDING");
    }
}
