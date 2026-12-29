package com.musclelab.model;

import com.musclelab.model.contract.Verifiable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Membership member gym (AGENTS2.md 6.1).
 *
 * <p>Semantik (deviasi #2): {@code harga} = harga <b>per bulan</b>,
 * {@code durasi} = jumlah <b>bulan</b>, sehingga {@link #calculatePrice()}
 * = {@code harga × durasi}. Status berubah hanya lewat method aksi
 * ({@link #activate()}, {@link #extendMembership()}, {@link #deactivate()}),
 * tanpa setter publik untuk status/tanggal (aturan #7).
 *
 * <p>{@link #isActive()} dihitung dari status DAN tanggal berakhir: member
 * yang melewati {@code tanggalBerakhir} dianggap tidak aktif meski belum
 * ada job yang mengubah statusnya menjadi {@code EXPIRED} (aturan #10).
 */
@Entity
@Table(name = "memberships")
public class Membership implements Verifiable {

    @Id
    @Column(name = "membership_id")
    private String membershipId;

    @Column(name = "member_id", nullable = false, unique = true)
    private String memberId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipe_membership", nullable = false)
    private MembershipType tipeMembership;

    @Column(name = "harga", nullable = false)
    private double harga;

    @Column(name = "durasi", nullable = false)
    private int durasi;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "membership_benefits", joinColumns = @JoinColumn(name = "membership_id"))
    @Column(name = "benefit")
    private List<String> benefits = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MembershipStatus status;

    @Column(name = "tanggal_mulai")
    private LocalDate tanggalMulai;

    @Column(name = "tanggal_berakhir")
    private LocalDate tanggalBerakhir;

    protected Membership() {
        // untuk JPA
    }

    /** Membuat membership berstatus {@code INACTIVE} (snapshot harga/durasi paket saat dipilih). */
    public Membership(String memberId, MembershipType tipe, double hargaPerBulan, int durasiBulan, List<String> benefits) {
        this.membershipId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.tipeMembership = tipe;
        this.harga = hargaPerBulan;
        this.durasi = durasiBulan;
        this.benefits = benefits == null ? new ArrayList<>() : new ArrayList<>(benefits);
        this.status = MembershipStatus.INACTIVE;
    }

    /** Harga total: harga per bulan × durasi (bulan). */
    public double calculatePrice() {
        return harga * durasi;
    }

    /**
     * Mengaktifkan membership: mengisi tanggal mulai (bila belum ada) dan
     * tanggal berakhir = hari ini + durasi bulan, status {@code ACTIVE}.
     * Hanya boleh dipanggil setelah pembayaran terverifikasi (diorkestrasi
     * PaymentService). Memanggil pada membership yang sudah ACTIVE tidak
     * mengubah apa pun (perpanjangan memakai {@link #extendMembership()}).
     */
    public void activate() {
        if (status == MembershipStatus.ACTIVE) {
            return;
        }
        LocalDate today = LocalDate.now();
        if (tanggalMulai == null) {
            tanggalMulai = today;
        }
        if (status == MembershipStatus.SUSPENDED && tanggalBerakhir != null
                && !tanggalBerakhir.isBefore(today)) {
            status = MembershipStatus.ACTIVE;
            return;
        }
        tanggalBerakhir = today.plusMonths(durasi);
        status = MembershipStatus.ACTIVE;
    }

    /** Perpanjangan: tambah durasi bulan dari tanggalBerakhir bila masih aktif, dari hari ini bila kedaluwarsa. */
    public void extendMembership() {
        LocalDate base = isActive() && tanggalBerakhir != null ? tanggalBerakhir : LocalDate.now();
        if (tanggalMulai == null) {
            tanggalMulai = LocalDate.now();
        }
        tanggalBerakhir = base.plusMonths(durasi);
        status = MembershipStatus.ACTIVE;
    }

    /** Menonaktifkan membership (dipakai saat refund oleh admin). */
    public void deactivate() {
        this.status = MembershipStatus.INACTIVE;
    }

    /** Menangguhkan membership (hanya admin, P2 — tampil di mockup Gambar 10). */
    public void suspend() {
        if (status == MembershipStatus.ACTIVE) {
            status = MembershipStatus.SUSPENDED;
        }
    }

    /** Mengganti snapshot paket; hanya untuk membership yang belum aktif. */
    public void ubahPaket(MembershipType tipe, double hargaPerBulan, int durasiBulan, List<String> newBenefits) {
        if (isActive()) {
            throw new IllegalStateException(
                    "Membership yang masih aktif tidak dapat diganti paketnya; gunakan perpanjangan.");
        }
        this.tipeMembership = tipe;
        this.harga = hargaPerBulan;
        this.durasi = durasiBulan;
        this.benefits = newBenefits == null ? new ArrayList<>() : new ArrayList<>(newBenefits);
    }

    public boolean isActive() {
        return status == MembershipStatus.ACTIVE
                && tanggalBerakhir != null
                && !tanggalBerakhir.isBefore(LocalDate.now());
    }

    /** Kontrak {@link Verifiable}: dipakai Anggota 1 untuk check-in. */
    @Override
    public boolean verify() {
        return isActive();
    }

    public String getMembershipDetails() {
        return "Membership " + membershipId
                + " | member=" + memberId
                + " | tipe=" + tipeMembership
                + " | harga/bulan=" + harga
                + " | durasi=" + durasi + " bulan"
                + " | total=" + calculatePrice()
                + " | status=" + status
                + " | berakhir=" + tanggalBerakhir
                + " | benefits=" + benefits;
    }

    public String getMembershipId() {
        return membershipId;
    }

    public String getMemberId() {
        return memberId;
    }

    public MembershipType getTipeMembership() {
        return tipeMembership;
    }

    public double getHarga() {
        return harga;
    }

    public int getDurasi() {
        return durasi;
    }

    public List<String> getBenefits() {
        return List.copyOf(benefits);
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public LocalDate getTanggalBerakhir() {
        return tanggalBerakhir;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Membership membership)) {
            return false;
        }
        return membershipId != null && membershipId.equals(membership.membershipId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(membershipId);
    }
}
