package com.musclelab.model.port;

import java.util.List;
import java.util.Optional;

/**
 * Port ke modul Anggota 1 ({@code Member}) untuk mencari/menyimpan data member.
 * Stub in-memory sementara pada T1.9; diganti implementasi asli pada T5.1.
 */
public interface MemberDirectory {

    Optional<MemberInfo> findById(String memberId);

    List<MemberInfo> findAll();

    MemberInfo save(MemberInfo member);

    boolean emailExists(String email, String excludeMemberId);

    /** Soft delete: menandai member tidak aktif (bukan hapus permanen). */
    void deactivate(String memberId);
}
