package com.musclelab.model.port;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Satu slot waktu sesi yang dapat ditawarkan sebagai alternatif booking. */
public record TimeSlot(LocalDate date, String time) {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Format tampil untuk UI, misalnya {@code 2026-12-21 09:00}. */
    public String format() {
        return date.format(FORMATTER) + " " + time;
    }

    @Override
    public String toString() {
        return format();
    }
}
