package com.musclelab.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;

/** STUB sementara milik Anggota 2. Hapus/ganti saat class asli di-merge. */
@Entity
public class Membership {
    @Id
    private String membershipId;

    private String status;

    private LocalDate tanggalBerakhir;

    protected Membership() {
    }

    public Membership(String membershipId) {
        this.membershipId = membershipId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTanggalBerakhir(LocalDate tanggalBerakhir) {
        this.tanggalBerakhir = tanggalBerakhir;
    }

    public boolean isActive() {
        return "ACTIVE".equals(status)
                && (tanggalBerakhir == null || !tanggalBerakhir.isBefore(LocalDate.now()));
    }
}
