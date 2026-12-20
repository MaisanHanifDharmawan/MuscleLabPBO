package com.musclelab.model.port;

/**
 * Port ke modul Anggota 2 ({@code Membership.isActive()}).
 * Diimplementasikan stub sementara pada T1.1; diganti implementasi asli pada T6.1.
 */
public interface MembershipStatusProvider {

    boolean isActive(String memberId);
}
