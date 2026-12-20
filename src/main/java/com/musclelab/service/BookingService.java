package com.musclelab.service;

import com.musclelab.model.Booking;
import com.musclelab.model.BookingStatus;
import com.musclelab.model.port.MembershipStatusProvider;
import com.musclelab.model.port.TimeSlot;
import com.musclelab.model.port.TrainerAvailabilityProvider;
import com.musclelab.model.port.TrainerDirectory;
import com.musclelab.model.port.TrainerInfo;
import com.musclelab.repository.BookingRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Alur booking dan konfirmasi sesi (AGENTS.md 7.1–7.2).
 * Validasi berurutan dan berhenti di kegagalan pertama dengan pesan
 * yang jelas dalam Bahasa Indonesia; penolakan tidak menyimpan apa pun.
 * Semua cek kepemilikan dilakukan di server (scoped by authenticated user
 * yang diteruskan view dari SecurityContext).
 */
@Service
@Transactional
public class BookingService {

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    private final BookingRepository bookingRepository;
    private final MembershipStatusProvider membershipStatusProvider;
    private final TrainerAvailabilityProvider trainerAvailabilityProvider;
    private final TrainerDirectory trainerDirectory;

    public BookingService(BookingRepository bookingRepository,
                          MembershipStatusProvider membershipStatusProvider,
                          TrainerAvailabilityProvider trainerAvailabilityProvider,
                          TrainerDirectory trainerDirectory) {
        this.bookingRepository = bookingRepository;
        this.membershipStatusProvider = membershipStatusProvider;
        this.trainerAvailabilityProvider = trainerAvailabilityProvider;
        this.trainerDirectory = trainerDirectory;
    }

    /** Daftar trainer untuk {@code chooseTrainer()} (T2.3). */
    public List<TrainerInfo> listTrainers() {
        return trainerDirectory.findAll();
    }

    public Optional<TrainerInfo> findTrainer(String trainerId) {
        return trainerDirectory.findById(trainerId);
    }

    /**
     * Membuat booking baru berstatus {@code PENDING} (T2.1).
     * Urutan validasi mengikuti AGENTS.md 7.1; bila trainer tidak tersedia
     * atau slot bentrok, hasil memuat slot alternatif (T2.2).
     */
    public BookingResult createBooking(String memberId, String trainerId,
                                       LocalDate sessionDate, String sessionTime, String notes) {
        if (memberId == null || memberId.isBlank()) {
            return BookingResult.failure("Anda harus login sebagai member terlebih dahulu.");
        }
        if (trainerId == null || trainerId.isBlank() || trainerDirectory.findById(trainerId).isEmpty()) {
            return BookingResult.failure("Trainer tidak ditemukan. Silakan pilih trainer dari daftar trainer.");
        }
        if (!membershipStatusProvider.isActive(memberId)) {
            return BookingResult.failure(
                    "Membership Anda tidak aktif. Perpanjang membership terlebih dahulu untuk membuat booking.");
        }
        if (!isValidFutureSlot(sessionDate, sessionTime)) {
            return BookingResult.failure(
                    "Tanggal atau jam tidak valid atau sudah lewat. Silakan pilih tanggal dan jam yang akan datang.");
        }
        if (!trainerAvailabilityProvider.isAvailable(trainerId, sessionDate, sessionTime)) {
            List<TimeSlot> alternatives =
                    trainerAvailabilityProvider.suggestSlots(trainerId, sessionDate);
            return BookingResult.failure(
                    "Trainer tidak tersedia pada slot yang dipilih. Berikut slot alternatif terdekat yang tersedia.",
                    alternatives);
        }
        if (bookingRepository.existsByTrainerIdAndSessionDateAndSessionTimeAndStatusIn(
                trainerId, sessionDate, sessionTime, ACTIVE_STATUSES)) {
            List<TimeSlot> alternatives =
                    trainerAvailabilityProvider.suggestSlots(trainerId, sessionDate);
            return BookingResult.failure(
                    "Slot tersebut bentrok dengan booking lain. Silakan pilih slot alternatif berikut.",
                    alternatives);
        }

        Booking booking = new Booking(memberId, trainerId, sessionDate, sessionTime, notes);
        if (!booking.createBooking()) {
            return BookingResult.failure("Data booking tidak lengkap. Periksa kembali isian Anda.");
        }
        bookingRepository.save(booking);
        return BookingResult.success(booking,
                "Booking berhasil dibuat dengan status PENDING. Menunggu konfirmasi trainer.");
    }

    /** Riwayat booking milik member sendiri (T2.3/T3.4). */
    @Transactional(readOnly = true)
    public List<Booking> viewBookingHistory(String memberId) {
        return bookingRepository.findByMemberIdOrderBySessionDateDescSessionTimeDesc(memberId);
    }

    /** Jadwal sesi trainer ini: booking PENDING dan CONFIRMED (T3.2). */
    @Transactional(readOnly = true)
    public List<Booking> viewTrainingSchedule(String trainerId) {
        return bookingRepository.findByTrainerIdAndStatusInOrderBySessionDateAscSessionTimeAsc(
                trainerId, ACTIVE_STATUSES);
    }

    /** Konfirmasi sesi oleh trainer pemilik booking (T3.1). */
    public BookingResult confirmBooking(String bookingId, String trainerId) {
        Optional<Booking> found = bookingRepository.findById(bookingId);
        if (found.isEmpty()) {
            return BookingResult.failure("Booking tidak ditemukan.");
        }
        Booking booking = found.get();
        if (trainerId == null || !trainerId.equals(booking.getTrainerId())) {
            return BookingResult.failure("Booking ini bukan milik Anda, sehingga tidak dapat dikonfirmasi.");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            return BookingResult.failure("Hanya booking berstatus PENDING yang dapat dikonfirmasi.");
        }
        booking.confirmBooking(trainerId);
        bookingRepository.save(booking);
        return BookingResult.success(booking, "Booking berhasil dikonfirmasi.");
    }

    /** Pembatalan booking oleh member pemiliknya (T2.4). */
    public BookingResult cancelBooking(String bookingId, String memberId) {
        Optional<Booking> found = bookingRepository.findById(bookingId);
        if (found.isEmpty()) {
            return BookingResult.failure("Booking tidak ditemukan.");
        }
        Booking booking = found.get();
        if (memberId == null || !memberId.equals(booking.getMemberId())) {
            return BookingResult.failure("Booking ini bukan milik Anda.");
        }
        if (!booking.cancelBooking()) {
            return BookingResult.failure("Booking sudah dibatalkan dan tidak dapat diubah lagi.");
        }
        bookingRepository.save(booking);
        return BookingResult.success(booking, "Booking berhasil dibatalkan.");
    }

    /** Perubahan jadwal booking oleh member pemiliknya (T2.4), dengan validasi slot yang sama. */
    public BookingResult rescheduleBooking(String bookingId, String memberId,
                                           LocalDate newDate, String newTime) {
        Optional<Booking> found = bookingRepository.findById(bookingId);
        if (found.isEmpty()) {
            return BookingResult.failure("Booking tidak ditemukan.");
        }
        Booking booking = found.get();
        if (memberId == null || !memberId.equals(booking.getMemberId())) {
            return BookingResult.failure("Booking ini bukan milik Anda.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return BookingResult.failure("Booking yang sudah dibatalkan tidak dapat diubah jadwalnya.");
        }
        if (!isValidFutureSlot(newDate, newTime)) {
            return BookingResult.failure(
                    "Tanggal atau jam baru tidak valid atau sudah lewat. Silakan pilih slot yang akan datang.");
        }
        boolean sameSlot = newDate.equals(booking.getSessionDate())
                && newTime.equals(booking.getSessionTime());
        if (!sameSlot) {
            if (!trainerAvailabilityProvider.isAvailable(booking.getTrainerId(), newDate, newTime)) {
                return BookingResult.failure(
                        "Trainer tidak tersedia pada slot baru tersebut. Berikut slot alternatif terdekat.",
                        trainerAvailabilityProvider.suggestSlots(booking.getTrainerId(), newDate));
            }
            if (bookingRepository.existsByTrainerIdAndSessionDateAndSessionTimeAndStatusIn(
                    booking.getTrainerId(), newDate, newTime, ACTIVE_STATUSES)) {
                return BookingResult.failure(
                        "Slot baru tersebut bentrok dengan booking lain. Silakan pilih slot alternatif berikut.",
                        trainerAvailabilityProvider.suggestSlots(booking.getTrainerId(), newDate));
            }
        }
        if (!booking.rescheduleBooking(newDate, newTime)) {
            return BookingResult.failure("Perubahan jadwal tidak valid untuk booking ini.");
        }
        bookingRepository.save(booking);
        return BookingResult.success(booking, "Jadwal booking berhasil diubah.");
    }

    private boolean isValidFutureSlot(LocalDate date, String time) {
        return date != null
                && !date.isBefore(LocalDate.now())
                && time != null
                && TIME_PATTERN.matcher(time).matches();
    }
}
