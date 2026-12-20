package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Booking sesi personal trainer (AGENTS.md 6.1).
 *
 * <p>Transisi status yang diizinkan: {@code baru -> PENDING -> CONFIRMED},
 * dan {@code PENDING/CONFIRMED -> CANCELLED}. {@code CANCELLED} bersifat final;
 * {@code CONFIRMED} tidak bisa kembali ke {@code PENDING}. Semua perubahan
 * status hanya lewat method bernama aksi — tidak ada setter publik untuk status.
 * Method yang mengembalikan {@code boolean} mengembalikan {@code false} untuk
 * transisi/validasi yang ditolak (dipilih konsisten untuk seluruh modul);
 * {@code updateStatus} melempar {@link IllegalStateException} bila transisi tidak valid.
 */
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @Column(name = "booking_id")
    private String bookingId;

    @Column(name = "member_id", nullable = false)
    private String memberId;

    @Column(name = "trainer_id", nullable = false)
    private String trainerId;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "session_time", nullable = false)
    private String sessionTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status;

    @Column(name = "notes")
    private String notes;

    protected Booking() {
        // untuk JPA
    }

    public Booking(String memberId, String trainerId, LocalDate sessionDate, String sessionTime, String notes) {
        this.memberId = memberId;
        this.trainerId = trainerId;
        this.sessionDate = sessionDate;
        this.sessionTime = sessionTime;
        this.notes = notes;
        this.status = BookingStatus.PENDING;
    }

    /**
     * Membuat booking sesuai proposal: memberi id bila belum ada dan
     * memastikan status awal {@code PENDING}. Mengembalikan {@code true} bila
     * field wajib terisi; {@code false} bila tidak valid.
     */
    public boolean createBooking() {
        if (isBlank(memberId) || isBlank(trainerId) || sessionDate == null || isBlank(sessionTime)) {
            return false;
        }
        if (bookingId == null) {
            bookingId = UUID.randomUUID().toString();
        }
        if (status == null) {
            status = BookingStatus.PENDING;
        }
        return status == BookingStatus.PENDING;
    }

    /** Konfirmasi sesi (Fase 3): hanya dari {@code PENDING}. */
    public boolean confirmBooking() {
        if (status != BookingStatus.PENDING) {
            return false;
        }
        status = BookingStatus.CONFIRMED;
        return true;
    }

    /**
     * Konfirmasi dengan validasi kepemilikan: hanya trainer pemilik booking
     * yang boleh mengonfirmasi (aturan bisnis #5, AGENTS.md 7.2).
     */
    public boolean confirmBooking(String trainerId) {
        if (trainerId == null || !trainerId.equals(this.trainerId)) {
            return false;
        }
        return confirmBooking();
    }

    /** Pembatalan dari {@code PENDING}/{@code CONFIRMED}; {@code CANCELLED} final. */
    public boolean cancelBooking() {
        if (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED) {
            status = BookingStatus.CANCELLED;
            return true;
        }
        return false;
    }

    /**
     * Mengubah status lewat aturan transisi yang sama (bukan jalan pintas).
     *
     * @throws IllegalStateException bila transisi yang diminta tidak diizinkan
     * @throws IllegalArgumentException bila nilai status tidak dikenal
     */
    public void updateStatus(String newStatus) {
        BookingStatus target;
        try {
            target = BookingStatus.valueOf(newStatus.trim().toUpperCase());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Status booking tidak dikenal: " + newStatus, ex);
        }
        if (!canTransitionTo(target)) {
            throw new IllegalStateException(
                    "Transisi status " + status + " -> " + target + " tidak diizinkan");
        }
        this.status = target;
    }

    /** Pindah tanggal sesi; ditolak bila sudah dibatalkan, tanggal kosong, atau di masa lalu. */
    public boolean rescheduleBooking(LocalDate newDate) {
        if (status == BookingStatus.CANCELLED || newDate == null || newDate.isBefore(LocalDate.now())) {
            return false;
        }
        this.sessionDate = newDate;
        return true;
    }

    /** Pindah tanggal + jam sesi dengan validasi yang sama seperti {@link #rescheduleBooking(LocalDate)}. */
    public boolean rescheduleBooking(LocalDate newDate, String newTime) {
        if (isBlank(newTime) || !rescheduleBooking(newDate)) {
            return false;
        }
        this.sessionTime = newTime;
        return true;
    }

    public String getBookingDetails() {
        return "Booking " + bookingId
                + " | member=" + memberId
                + " | trainer=" + trainerId
                + " | tanggal=" + sessionDate
                + " | jam=" + sessionTime
                + " | status=" + status
                + " | catatan=" + (notes == null ? "-" : notes);
    }

    static boolean canTransitionTo(BookingStatus from, BookingStatus to) {
        if (from == null || to == null || from == to) {
            return false;
        }
        return switch (to) {
            case CONFIRMED -> from == BookingStatus.PENDING;
            case CANCELLED -> from == BookingStatus.PENDING || from == BookingStatus.CONFIRMED;
            case PENDING -> false;
        };
    }

    private boolean canTransitionTo(BookingStatus target) {
        return canTransitionTo(this.status, target);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getTrainerId() {
        return trainerId;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public String getSessionTime() {
        return sessionTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Booking booking)) {
            return false;
        }
        return bookingId != null && bookingId.equals(booking.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(bookingId);
    }
}
