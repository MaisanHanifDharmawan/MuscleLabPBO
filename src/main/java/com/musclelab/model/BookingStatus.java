package com.musclelab.model;

/**
 * Status booking (AGENTS.md 6.1). Nilai {@code CANCELLED} ditambahkan dari
 * proposal karena ada {@code cancelBooking()} (deviasi #5).
 */
public enum BookingStatus {
    PENDING,
    CONFIRMED,
    CANCELLED
}
