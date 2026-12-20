package com.musclelab.controller;

import com.musclelab.model.Booking;
import com.musclelab.model.port.TrainerInfo;
import com.musclelab.service.BookingResult;
import com.musclelab.service.BookingService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Controller alur booking member (T2.3/T2.5).
 *
 * <p>Class {@code Member} milik Anggota 1 belum ada di repo, sehingga method
 * {@code Member.chooseTrainer()/bookPersonalTrainer()/viewBookingHistory()}
 * diimplementasikan sebagai facade di sini (deviasi dicatat di AGENTS.md §10).
 * TODO(T6.1): pindahkan ke {@code Member} asli saat class-nya tersedia.
 * Parameter {@code sessionTime} ditambahkan ke spesifikasi proposal
 * {@code bookPersonalTrainer(trainerId, tanggal)} (deviasi #2).
 */
@Component
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** {@code Member.chooseTrainer()} — daftar trainer yang dapat dipilih. */
    public List<TrainerInfo> chooseTrainer() {
        return bookingService.listTrainers();
    }

    /** {@code Member.bookPersonalTrainer(...)} — cek membership + ketersediaan, status PENDING. */
    public BookingResult bookPersonalTrainer(String memberId, String trainerId,
                                             LocalDate sessionDate, String sessionTime, String notes) {
        return bookingService.createBooking(memberId, trainerId, sessionDate, sessionTime, notes);
    }

    /** {@code Member.viewBookingHistory()} — riwayat milik member sendiri. */
    public List<Booking> viewBookingHistory(String memberId) {
        return bookingService.viewBookingHistory(memberId);
    }

    public BookingResult cancelBooking(String bookingId, String memberId) {
        return bookingService.cancelBooking(bookingId, memberId);
    }

    public BookingResult rescheduleBooking(String bookingId, String memberId,
                                           LocalDate newDate, String newTime) {
        return bookingService.rescheduleBooking(bookingId, memberId, newDate, newTime);
    }
}
