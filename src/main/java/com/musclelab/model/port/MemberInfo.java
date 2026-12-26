package com.musclelab.model.port;

import java.util.Objects;

/**
 * Gambaran data member untuk kebutuhan modul Anggota 2 (daftar member admin).
 * Bukan entity {@code Member} asli milik Anggota 1 — hanya DTO port.
 * Tidak ada field password di sini (aturan #9: admin tidak pernah melihat
 * password member dalam bentuk teks).
 */
public class MemberInfo {

    private String memberId;
    private String name;
    private String email;
    private String phone;
    private boolean aktif;

    public MemberInfo(String memberId, String name, String email, String phone, boolean aktif) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.aktif = aktif;
    }

    public MemberInfo copy() {
        return new MemberInfo(memberId, name, email, phone, aktif);
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MemberInfo member)) {
            return false;
        }
        return Objects.equals(memberId, member.memberId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(memberId);
    }
}
