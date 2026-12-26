package com.musclelab.model.contract;

/**
 * Kontrak verifikasi lintas modul (T1.1, AGENTS2.md 6.4).
 * Diimplementasikan oleh {@code Payment} dan {@code Membership} (Anggota 2),
 * serta {@code CheckInRecord} milik Anggota 1 begitu class-nya tersedia.
 */
public interface Verifiable {

    boolean verify();
}
