package com.musclelab.model.port;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Stub sementara (T1.9) — daftar member dummy di memori.
 * TODO(T5.1): ganti dengan implementasi asli Anggota 1 ({@code Member}).
 * Tanpa logika bisnis penting; hanya penyimpanan sederhana untuk demo/test.
 * Perubahan di stub ini tidak persisten setelah aplikasi restart.
 */
@Component
public class StubMemberDirectory implements MemberDirectory {

    private final Map<String, MemberInfo> members = new LinkedHashMap<>();

    public StubMemberDirectory() {
        save(new MemberInfo("member-1", "Member Satu", "member1@musclelab.id", "0811000001", true));
        save(new MemberInfo("member-2", "Member Dua", "member2@musclelab.id", "0811000002", true));
        save(new MemberInfo("member-3", "Calon Member", "calon@musclelab.id", "0811000003", true));
    }

    @Override
    public synchronized Optional<MemberInfo> findById(String memberId) {
        MemberInfo member = members.get(memberId);
        return member == null ? Optional.empty() : Optional.of(member.copy());
    }

    @Override
    public synchronized List<MemberInfo> findAll() {
        List<MemberInfo> result = new ArrayList<>();
        members.values().forEach(m -> result.add(m.copy()));
        return result;
    }

    @Override
    public synchronized MemberInfo save(MemberInfo member) {
        members.put(member.getMemberId(), member.copy());
        return member.copy();
    }

    @Override
    public synchronized boolean emailExists(String email, String excludeMemberId) {
        if (email == null) {
            return false;
        }
        return members.values().stream()
                .filter(m -> !m.getMemberId().equals(excludeMemberId))
                .anyMatch(m -> email.equalsIgnoreCase(m.getEmail()));
    }

    @Override
    public synchronized void deactivate(String memberId) {
        MemberInfo member = members.get(memberId);
        if (member != null) {
            member.setAktif(false);
        }
    }
}
