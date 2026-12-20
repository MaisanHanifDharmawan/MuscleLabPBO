package com.musclelab.controller;

import com.musclelab.model.Booking;
import com.musclelab.service.BookingResult;
import com.musclelab.service.BookingService;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Controller konfirmasi sesi oleh trainer (T3.2/T3.3).
 *
 * <p>Class {@code PersonalTrainer} milik Anggota 1 belum ada di repo, sehingga
 * {@code viewTrainingSchedule()}/{@code confirmTrainingSession()} diimplementasikan
 * sebagai facade di sini (deviasi dicatat di AGENTS.md §10).
 * TODO(T6.1): pindahkan ke {@code PersonalTrainer} asli saat tersedia.
 * Daftar yang dikembalikan adalah booking sesi milik trainer (bukan
 * {@code List<Schedule>}) karena yang dikonfirmasi adalah {@code Booking} (deviasi #6).
 */
@Component
public class TrainingController {

    private final BookingService bookingService;

    public TrainingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** {@code PersonalTrainer.viewTrainingSchedule()} — sesi (pending+confirmed) milik trainer ini. */
    public List<Booking> viewTrainingSchedule(String trainerId) {
        return bookingService.viewTrainingSchedule(trainerId);
    }

    /** {@code PersonalTrainer.confirmTrainingSession(bookingId)} — validasi kepemilikan di service. */
    public BookingResult confirmTrainingSession(String bookingId, String trainerId) {
        return bookingService.confirmBooking(bookingId, trainerId);
    }
}
