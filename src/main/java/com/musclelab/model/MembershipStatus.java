package com.musclelab.model;

/**
 * Status membership (AGENTS2.md 6.1, deviasi #3): {@code INACTIVE} (belum
 * bayar) -> {@code ACTIVE} -> {@code EXPIRED}; {@code SUSPENDED} hanya oleh
 * admin. Kedaluwarsa juga dihitung dari tanggal di {@code isActive()}.
 */
public enum MembershipStatus {
    INACTIVE,
    ACTIVE,
    EXPIRED,
    SUSPENDED
}
