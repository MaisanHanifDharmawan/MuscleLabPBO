package com.musclelab.service;

import com.musclelab.model.Booking;
import com.musclelab.model.port.TimeSlot;
import java.util.List;

/**
 * Hasil operasi booking (AGENTS.md 7.1): bukan sekadar boolean, agar UI
 * dapat menampilkan alasan penolakan dan slot alternatif.
 */
public record BookingResult(boolean success, Booking booking, String message, List<TimeSlot> alternativeSlots) {

    public BookingResult {
        alternativeSlots = alternativeSlots == null ? List.of() : List.copyOf(alternativeSlots);
    }

    public static BookingResult success(Booking booking, String message) {
        return new BookingResult(true, booking, message, List.of());
    }

    public static BookingResult failure(String message) {
        return new BookingResult(false, null, message, List.of());
    }

    public static BookingResult failure(String message, List<TimeSlot> alternativeSlots) {
        return new BookingResult(false, null, message, alternativeSlots);
    }
}
