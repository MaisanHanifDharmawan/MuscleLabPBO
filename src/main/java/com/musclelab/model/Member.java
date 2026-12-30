package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "members")
public class Member extends User {

    @Column(name = "member_code", nullable = false, unique = true)
    private String memberId; // kode bisnis, dipakai login "Member ID"

    private String namaMember;

    private String membershipStatus = "INACTIVE";

    private LocalDate tanggalRegistrasi;

    @OneToMany(mappedBy = "member") // agregasi Member ◇ CheckInRecord
    private List<CheckInRecord> checkInRecords = new ArrayList<>();

    protected Member() {
    }

    public Member(String namaMember, String username, String email, String nomorTelepon) {
        this("MBR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                namaMember, username, email, nomorTelepon);
    }

    /** Dengan ID bisnis eksplisit (data demo, mis. "member-1"). */
    public Member(String memberId, String namaMember, String username, String email, String nomorTelepon) {
        super(username, email, nomorTelepon);
        this.memberId = memberId;
        this.namaMember = namaMember;
        this.tanggalRegistrasi = LocalDate.now();
    }

    /** Validasi isi objek. Cek email unik dan penyimpanan dilakukan service. */
    public boolean register() {
        return !isBlank(namaMember)
                && !isBlank(getUsername())
                && isValidEmail(getEmail())
                && isValidPhone(getNomorTelepon())
                && !isBlank(getPassword());
    }

    @Override
    public boolean login() {
        return memberId != null && !isBlank(getPassword());
    }

    @Override
    public Role getRole() {
        return Role.MEMBER;
    }

    @Override
    public List<Schedule> viewSchedule() {
        return new ArrayList<>(); // TODO Anggota 4: jadwal kelas yang diikuti member
    }

    /**
     * Membuat CheckInRecord; hanya terverifikasi jika membership aktif.
     * Membership milik Anggota 2 terhubung lewat memberId (bukan relasi JPA),
     * sehingga service yang mengambilnya dan meneruskannya ke sini.
     */
    public CheckInRecord checkInGym(Membership membership) {
        CheckInRecord record = new CheckInRecord(this, membership);
        record.recordCheckIn();
        return record;
    }

    // ---- Kerangka method milik modul lain ----
    public void pilihMembership(String tipe) {
        throw new UnsupportedOperationException("TODO Anggota 2");
    }

    public List<GymClass> viewClass() {
        throw new UnsupportedOperationException("TODO Anggota 4");
    }

    public PersonalTrainer chooseTrainer(String trainerId) {
        throw new UnsupportedOperationException("TODO Anggota 3");
    }

    public Booking bookPersonalTrainer(String trainerId, LocalDate tanggal) {
        throw new UnsupportedOperationException("TODO Anggota 3");
    }

    public List<Booking> viewBookingHistory() {
        throw new UnsupportedOperationException("TODO Anggota 3");
    }

    public String chatWithBot(String pesan) {
        throw new UnsupportedOperationException("TODO Anggota 3");
    }

    public String getMemberId() {
        return memberId;
    }

    public String getNamaMember() {
        return namaMember;
    }

    public void setNamaMember(String namaMember) {
        if (isBlank(namaMember)) {
            throw new IllegalArgumentException("Nama member tidak boleh kosong");
        }
        this.namaMember = namaMember;
    }

    public String getMembershipStatus() {
        return membershipStatus;
    }

    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    public LocalDate getTanggalRegistrasi() {
        return tanggalRegistrasi;
    }

    public List<CheckInRecord> getCheckInRecords() {
        return Collections.unmodifiableList(checkInRecords);
    }
}
