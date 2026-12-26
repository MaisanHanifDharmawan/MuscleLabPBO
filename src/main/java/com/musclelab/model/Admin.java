package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "admins")
public class Admin extends User {

    @Column(name = "admin_code", nullable = false, unique = true)
    private String adminId;

    private String namaAdmin;

    private String levelAkses;

    protected Admin() {
    }

    public Admin(String namaAdmin, String levelAkses, String username, String email, String nomorTelepon) {
        super(username, email, nomorTelepon);
        this.adminId = "ADM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.namaAdmin = namaAdmin;
        this.levelAkses = levelAkses;
    }

    @Override
    public boolean login() {
        return adminId != null && !isBlank(levelAkses) && !isBlank(getPassword());
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public List<Schedule> viewSchedule() {
        return new ArrayList<>(); // TODO Anggota 4: seluruh jadwal (lewat service)
    }

    // ---- Kerangka method milik modul lain ----
    public void manageDataMember(String aksi, Member member) {
        throw new UnsupportedOperationException("TODO Anggota 2");
    }

    public void manageSchedule(Schedule schedule) {
        throw new UnsupportedOperationException("TODO Anggota 4");
    }

    public TrainerAssignment assignTrainer(String trainerId, String scheduleId) {
        throw new UnsupportedOperationException("TODO Anggota 4");
    }

    public List<Member> viewAllMembers() {
        throw new UnsupportedOperationException("TODO Anggota 2");
    }

    public List<Booking> viewAllBookings() {
        throw new UnsupportedOperationException("TODO Anggota 3");
    }

    public String getAdminId() {
        return adminId;
    }

    public String getNamaAdmin() {
        return namaAdmin;
    }

    public String getLevelAkses() {
        return levelAkses;
    }

    public void setLevelAkses(String levelAkses) {
        if (isBlank(levelAkses)) {
            throw new IllegalArgumentException("Level akses tidak boleh kosong");
        }
        this.levelAkses = levelAkses;
    }
}
