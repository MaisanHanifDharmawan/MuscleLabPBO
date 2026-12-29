# AGENTS2.md — Modul Anggota 2: Membership, Pembayaran, dan Data Member

File ini adalah **instruksi kerja untuk AI agent** (dan acuan manusia) yang mengerjakan **modul Anggota 2** proyek MuscleLab.
Pengerjaan **bertahap sesuai progress**: baca file ini di awal setiap sesi, kerjakan **task pertama yang belum dicentang**, lalu perbarui progress.

Konteks proyek ada di [`README.md`](./README.md). Sumber kebenaran desain: dokumen proposal (class diagram, Bab II).
Modul Anggota 3 ada di [`AGENTS.md`](./AGENTS.md); modul ini saling bergantung dengannya (lihat bagian 5).

---

## 0. Cara Memakai File Ini (Alur Tiap Sesi)

1. Baca **Progress Tracker (bagian 1)** dan **Progress Log (bagian 11)**. Ambil task `[ ]` paling atas yang dependensinya terpenuhi.
2. Kerjakan **satu task** (atau satu kelompok kecil berurutan) sampai kriteria selesainya terpenuhi.
3. Jalankan `mvn -q test`. Jangan centang task jika build merah.
4. Centang task (`[x]`), tambah satu baris di Progress Log (tanggal, task, catatan, keputusan).
5. Jika ada ambiguitas atau penyimpangan dari proposal, catat di **bagian 10**, pakai keputusan default yang aman, dan lanjut.
6. Commit kecil: `tipe(scope): ringkasan`, mis. `feat(payment): aktifkan membership setelah verify sukses`.

Jangan mengerjakan beberapa fase sekaligus.

**Prioritas urutan:** modul ini ada di **jalur kritis**. Anggota 1 (check-in) butuh `Verifiable` dan `Membership.isActive()`; Anggota 3 (booking) butuh `Membership.isActive()`. Kerjakan **T1.1 dan T1.8 paling awal** dan push cepat agar tidak menahan orang lain.

---

## 1. Progress Tracker

Legenda: `[ ]` belum, `[~]` sedang dikerjakan, `[x]` selesai.

### Fase 0 — Persiapan (Minggu 1)
- [x] **T0.1** Pastikan proyek Spring Boot jalan (`mvn spring-boot:run`) dan terhubung ke MySQL
- [x] **T0.2** Cek `pom.xml`: Spring Web, Spring Data JPA, MySQL driver, Spring Security, Vaadin, JUnit 5 + Mockito
- [x] **T0.3** Buat branch `feature/anggota-2-membership-payment` — diputuskan langsung dikerjakan di `main` (tanpa branch baru)
- [x] **T0.4** Buat package modul ini (bagian 4) dan skema tabel `memberships`, `payments`, `invoices`
- [x] **T0.5** Cek class milik anggota lain yang sudah ada (`User`, `Member`, `Admin`); catat mana yang belum → di-stub di T1.9 — hasil: ketiganya belum ada di repo, di-stub di T1.9

### Fase 1 — Model dan Repository (Minggu 2)
- [x] **T1.1** Interface `Verifiable` dan `Exportable` (bagian 6.4) — **push duluan, dipakai Anggota 1**
- [x] **T1.2** Entitas `Membership` + `MembershipType` + `MembershipStatus` (bagian 6.1)
- [x] **T1.3** Entitas `Payment` + `PaymentStatus` (bagian 6.2)
- [x] **T1.4** Entitas `Invoice`, komposisi dari `Payment` (bagian 6.3)
- [x] **T1.5** `MembershipRepository`, `PaymentRepository`, `InvoiceRepository`
- [x] **T1.6** Data awal (seed) paket membership: tipe, harga per bulan, durasi, benefit
- [x] **T1.7** Unit test model: `isActive()`, `calculatePrice()`, transisi status payment
- [x] **T1.8** Sediakan `MembershipService.isActive(memberId)` + adapter port milik modul lain (bagian 5) — **push duluan, dipakai Anggota 1 dan 3**
- [x] **T1.9** Stub dependensi dari modul lain (bagian 5)

### Fase 2 — Alur Membership dan Pembayaran (Minggu 3)
- [x] **T2.1** `Membership.getMembershipDetails()` dan `calculatePrice()`
- [x] **T2.2** Isi `Member.pilihMembership(tipe)` (buat membership berstatus belum aktif / menunggu bayar)
- [x] **T2.3** `PaymentMethodStrategy` + implementasi simulasi per metode; `Payment.processPayment()`
- [x] **T2.4** `Payment.verify()` sukses → `Membership.activate()` + `Payment.generateInvoice()`
- [x] **T2.5** Pembayaran gagal → status membership **tidak berubah**; tidak ada invoice
- [x] **T2.6** `MembershipController` + unit test alur lengkap (pilih → bayar → aktif)

### Fase 3 — Alur Lanjutan dan Admin (Minggu 4)
- [x] **T3.1** Isi `Admin.manageDataMember(aksi, member)`: tambah, ubah, hapus
- [x] **T3.2** Isi `Admin.viewAllMembers()` dengan pencarian dan filter (tipe, status)
- [x] **T3.3** `Membership.extendMembership()` (perpanjang setelah pembayaran sukses)
- [x] **T3.4** `Payment.refundPayment()` (oleh admin)
- [x] **T3.5** `Invoice.getInvoiceDetails()` dan `Invoice.export(format)` (CSV dan TXT; PDF opsional)
- [x] **T3.6** `AdminMemberController` + unit test

### Fase 4 — Halaman Vaadin (Minggu 5)
- [x] **T4.1** `MembershipView`: daftar paket, pilih paket, pilih metode, bayar (acuan Lampiran Gambar 3)
- [x] **T4.2** Riwayat pembayaran dan invoice (lihat dan unduh)
- [x] **T4.3** `MemberManagementView` (admin): tabel member, ringkasan jumlah, filter, aksi tambah/ubah/hapus (acuan Gambar 10)

### Fase 5 — Integrasi dan Hak Akses (Minggu 6)
- [ ] **T5.1** Ganti semua stub dengan implementasi asli milik Anggota 1, 3, 4
- [x] **T5.2** Role-based access: member hanya data sendiri; hanya `ADMIN` ke kelola data member dan refund
- [x] **T5.3** Pesan error jelas di UI untuk semua penolakan validasi
- [x] **T5.4** Uji ujung ke ujung: daftar → pilih paket → bayar → aktif → check-in berhasil (Anggota 1) → booking berhasil (Anggota 3)

### Fase 6 — Pengujian dan Kualitas (Minggu 7)
- [x] **T6.1** Lengkapi unit test untuk semua aturan bisnis bagian 3
- [ ] **T6.2** Jalankan SonarQube; perbaiki bug, code smell, isu keamanan di modul ini
- [x] **T6.3** Perbaiki bug hasil uji bersama

### Fase 7 — Finalisasi (Minggu 8)
- [x] **T7.1** Rapikan kode, hapus stub dan kode mati
- [x] **T7.2** Perbarui class diagram untuk semua penyimpangan (bagian 10)
- [x] **T7.3** Tulis bagian laporan modul ini; siapkan skenario demo

---

## 2. Ruang Lingkup Modul

**Milik Anggota 2 (dibuat dan diubah penuh):**
`Membership`, `Payment`, `Invoice`, interface `Verifiable` dan `Exportable`, repository-nya, `MembershipController`, `AdminMemberController`, `MembershipView`, `MemberManagementView`.

**Method di class milik orang lain yang diisi Anggota 2** (kerangka class dibuat Anggota 1):
- `Member.pilihMembership(tipe)`
- `Admin.manageDataMember(aksi, member)`
- `Admin.viewAllMembers()` *(default; konfirmasi dengan Anggota 1, lihat bagian 10)*

**Bukan milik Anggota 2 — jangan diubah** (kecuali sebatas di atas):
`User`, `PersonalTrainer`, `CheckInRecord`, `Booking`, `AIChatbot`, `Message`, `GymClass`, `Schedule`, `TrainerAssignment`, konfigurasi keamanan global.
Butuh perubahan di sana? Catat di bagian 10 dan minta pemiliknya, atau pakai port interface (bagian 5).

## 3. Aturan Bisnis Modul

1. Membership menjadi **aktif hanya setelah pembayaran berhasil** (`Payment.verify()` true).
2. Pembayaran **gagal** → status membership **tidak berubah**, tidak ada invoice.
3. Satu member punya paling banyak **satu** membership (relasi 1 ke 0..1). Membeli saat masih aktif = **perpanjangan**, bukan membership kedua.
4. `Invoice` hanya dibuat untuk payment `SUCCESS`, maksimal satu per payment (komposisi 1 ke 0..1).
5. Pembayaran hanya **simulasi**. Aplikasi **tidak boleh menerima, memproses, atau menyimpan** nomor kartu, rekening, atau kredensial pembayaran asli.
6. `processPayment()` bersifat **idempoten**: payment yang sudah `SUCCESS` tidak diproses ulang dan tidak mengaktifkan membership dua kali.
7. Status membership dan payment hanya berubah lewat method publik (`activate()`, `processPayment()`, `refundPayment()`, `extendMembership()`), tidak lewat setter.
8. Hanya `ADMIN` yang boleh mengelola data member dan refund. Member hanya boleh melihat membership, payment, dan invoice **miliknya sendiri**.
9. Admin tidak pernah melihat atau mengatur password member dalam bentuk teks (password tersimpan BCrypt, urusan Anggota 1).
10. `isActive()` dihitung dari status **dan** tanggal berakhir; membership yang lewat `tanggalBerakhir` dianggap `EXPIRED` meski belum ada job pembaruan.

## 4. Struktur Package (modul ini)

```
com.musclelab
├── model/
│   ├── Membership.java        // + MembershipType, MembershipStatus (enum)
│   ├── Payment.java           // + PaymentStatus (enum)
│   ├── Invoice.java
│   └── contract/
│       ├── Verifiable.java
│       └── Exportable.java
├── payment/
│   ├── PaymentMethodStrategy.java    // interface
│   ├── BankTransferSimulation.java
│   ├── EWalletSimulation.java
│   └── CardSimulation.java           // simulasi saja, tanpa data kartu
├── service/
│   ├── MembershipService.java        // isActive(memberId), katalog paket
│   └── PaymentService.java
├── repository/
│   ├── MembershipRepository.java
│   ├── PaymentRepository.java
│   └── InvoiceRepository.java
├── controller/
│   ├── MembershipController.java
│   └── AdminMemberController.java    // dipisah agar tidak bentrok dengan AdminController (Anggota 4)
└── view/
    ├── MembershipView.java
    └── MemberManagementView.java     // dipisah dari AdminView (dipakai bersama Anggota 4)
```

Nama class mengikuti proposal sedapat mungkin. Penambahan class bantu (strategy, service) dicatat untuk class diagram final.

## 5. Dependensi Antar Modul

### Yang dibutuhkan modul ini dari orang lain (pakai stub dulu)

| Port interface | Dibutuhkan untuk | Pemilik asli | Stub sementara |
|----------------|------------------|--------------|----------------|
| `MemberDirectory.findById(memberId)` / `save(member)` | Cari member, sinkronkan `Member.membershipStatus` | Anggota 1 (`Member`) | Daftar member dummy di memori |
| `CurrentUserProvider.role()` / `userId()` | Cek peran dan kepemilikan data | Anggota 1 (auth) | Pengguna uji tetap |

### Yang disediakan modul ini untuk orang lain (kontrak publik)

| Kontrak | Dipakai oleh | Catatan |
|---------|--------------|---------|
| `Verifiable.verify(): boolean` | Anggota 1 (`CheckInRecord`) | Push di T1.1 |
| `MembershipService.isActive(memberId): boolean` | Anggota 1 (check-in), Anggota 3 (booking) | Push di T1.8. Anggota 3 membuat port `MembershipStatusProvider`; sediakan adapter tipis yang memanggil service ini |
| `MembershipCatalog.listPlans()` read-only (nama, harga, durasi, benefit) | Anggota 3 (knowledge base chatbot) | Hanya data baca, tanpa data pribadi |

Aturan stub: tanda `// TODO(T5.1): ganti dengan implementasi asli`, tanpa logika bisnis penting di dalamnya, ditaruh di `src/test` atau `model/port`.

## 6. Spesifikasi Class (dari Proposal)

Semua atribut **private** (encapsulation). `Date` boleh diganti `LocalDate`/`LocalDateTime` untuk JPA; catat penyimpangannya.

### 6.1 `Membership` (implements `Verifiable`)

| Atribut | Tipe |
|---------|------|
| `membershipId` | String |
| `tipeMembership` | String (disarankan enum `MembershipType`) |
| `harga` | double |
| `durasi` | int |
| `benefits` | List\<String\> |
| `status` | String (disarankan enum `MembershipStatus`) |
| `tanggalBerakhir` | Date |

Method: `getMembershipDetails(): String`, `calculatePrice(): double`, `activate(): void`, `verify(): boolean`, `isActive(): boolean`, `extendMembership(): void`.

Semantik default:
- `harga` = harga **per bulan**, `durasi` = jumlah **bulan**. `calculatePrice()` = `harga × durasi`.
- `activate()` mengisi `tanggalBerakhir` = hari ini + `durasi` bulan dan status `ACTIVE`. Hanya boleh dipanggil setelah payment terverifikasi.
- `isActive()` = status `ACTIVE` **dan** `tanggalBerakhir` belum lewat.
- `verify()` = `isActive()` (membership masih berlaku), dipakai `CheckInRecord`.
- `extendMembership()` = tambah `durasi` bulan: dari `tanggalBerakhir` jika masih aktif, dari hari ini jika sudah kedaluwarsa.
- Status: `INACTIVE` (belum bayar) → `ACTIVE` → `EXPIRED`; `SUSPENDED` opsional (hanya admin, P2, tampil di mockup Gambar 10).

### 6.2 `Payment` (implements `Verifiable`)

| Atribut | Tipe |
|---------|------|
| `paymentId` | String |
| `memberId` | String |
| `membershipId` | String |
| `amount` | double |
| `paymentDate` | Date |
| `paymentMethod` | String |
| `status` | String (disarankan enum `PaymentStatus`: `PENDING`, `SUCCESS`, `FAILED`, `REFUNDED`) |

Method: `processPayment(): boolean`, `verify(): boolean`, `generateInvoice(): Invoice`, `refundPayment(): boolean`.

Semantik default:
- `processPayment()` memilih `PaymentMethodStrategy` dari `paymentMethod`, menjalankan simulasi, lalu set status `SUCCESS`/`FAILED`.
- `verify()` = status `SUCCESS` dan `amount` sama dengan `Membership.calculatePrice()`.
- `generateInvoice()` hanya jika `SUCCESS`; mengembalikan `Invoice` (komposisi).
- `refundPayment()` hanya dari `SUCCESS` → `REFUNDED`, oleh admin; membership terkait kembali `INACTIVE`.

Simulasi metode pembayaran (polymorphism):
```java
public interface PaymentMethodStrategy {
    String name();                 // mis. "BANK_TRANSFER", "E_WALLET", "CARD"
    boolean simulate(double amount);
}
```
Hasil simulasi harus **deterministik dan dapat diatur** (mis. mode `ALWAYS_SUCCESS`, `ALWAYS_FAIL` lewat konfigurasi/tes) agar test stabil dan demo bisa menunjukkan kasus gagal. Mockup menampilkan metode Credit Card, PayPal, Bank; samakan daftar metode UI dengan strategi yang ada.

### 6.3 `Invoice` (implements `Exportable`)

| Atribut | Tipe |
|---------|------|
| `invoiceId` | String |
| `paymentId` | String |
| `invoiceDate` | Date |
| `totalAmount` | double |

Method: `getInvoiceDetails(): String`, `export(format: String): File`.

Relasi: **komposisi** `Payment ◆ Invoice (1 ke 0..1)` → lifecycle mengikuti `Payment` (cascade + orphanRemoval).
`export()` mendukung minimal `"CSV"` dan `"TXT"`; format tak dikenal ditolak dengan pesan jelas. PDF opsional (P2) bila ada waktu.

### 6.4 Interface

| Interface | Method | Diimplementasi oleh |
|-----------|--------|---------------------|
| `Verifiable` | `+ verify(): boolean` | `Payment`, `Membership`, `CheckInRecord` (Anggota 1) |
| `Exportable` | `+ export(format: String): File` | `Invoice`, `Report` (lihat bagian 10 butir 6) |

### 6.5 Method di class milik anggota lain (diisi Anggota 2)

| Method | Perilaku |
|--------|----------|
| `Member.pilihMembership(tipe): void` | Cari paket sesuai `tipe`, buat `Membership` berstatus `INACTIVE` untuk member ini, siap dibayar |
| `Admin.manageDataMember(aksi, member): void` | `aksi` ∈ tambah / ubah / hapus. Validasi: email unik, field wajib terisi |
| `Admin.viewAllMembers(): List<Member>` | Daftar member beserta status keanggotaan; mendukung pencarian nama/email dan filter tipe/status |

## 7. Alur Terperinci

### 7.1 Membership dan Pembayaran (Fase 2)

1. Member membuka halaman paket → daftar dari `MembershipCatalog` (`getMembershipDetails()`).
2. Member memilih paket → `Member.pilihMembership(tipe)` membuat `Membership` `INACTIVE`.
   Jika member sudah punya membership aktif → alur diarahkan ke perpanjangan.
3. Member memilih metode → `Payment` dibuat (`PENDING`, `amount = calculatePrice()`).
4. `Payment.processPayment()` menjalankan simulasi.
5. Jika `verify()` **berhasil**:
   - `Membership.activate()` (atau `extendMembership()` bila perpanjangan)
   - `Member.membershipStatus` disinkronkan
   - `Payment.generateInvoice()` membuat `Invoice`
6. Jika **gagal**: status payment `FAILED`, membership tidak berubah, tampilkan pesan dan tawarkan coba lagi atau ganti metode.
7. Pembayaran ulang pada payment `SUCCESS` yang sama ditolak (idempoten).

### 7.2 Kelola Data Member oleh Admin (Fase 3)

1. Admin membuka daftar member → `viewAllMembers()` dengan ringkasan (total, aktif, kedaluwarsa, baru bulan ini), pencarian, filter, paginasi.
2. Tambah: validasi email unik dan field wajib → simpan.
3. Ubah: hanya data profil dan status keanggotaan; **bukan** password.
4. Hapus: default **nonaktifkan (soft delete)**, bukan hapus permanen, agar riwayat payment/booking tidak rusak (lihat bagian 10 butir 5).
5. Semua aksi ditolak jika pengguna bukan `ADMIN`.

### 7.3 Ekspor Invoice

Member membuka riwayat pembayaran → pilih invoice → `export("CSV" | "TXT")` → file diunduh. Member hanya bisa mengekspor invoice miliknya.

## 8. Standar Kode dan Pengujian

- Java 17, gaya Spring Boot. Satu tanggung jawab per class.
- Encapsulation: tanpa setter publik untuk `status` dan `tanggalBerakhir`; ubah lewat method aksi.
- Polymorphism lewat interface (`PaymentMethodStrategy`, `Verifiable`, `Exportable`), bukan `switch` tipe.
- Validasi input di batas sistem (controller/service); aturan bisnis di model.
- Uang: pertimbangkan `BigDecimal` untuk perhitungan; proposal memakai `double`, catat jika diganti.
- Jangan log atau simpan data pembayaran sensitif; konfigurasi rahasia lewat environment variable.
- Pesan error ke pengguna berbahasa Indonesia, jelas, tanpa stack trace.
- Tes: JUnit 5 + Mockito, gaya `Given–When–Then`. Minimal:

| Aturan | Tes minimal |
|--------|-------------|
| Bayar sukses | Membership `ACTIVE`, `tanggalBerakhir` benar, invoice terbuat |
| Bayar gagal | Membership tetap `INACTIVE`, tidak ada invoice |
| Bayar dua kali pada payment sama | Tidak diaktifkan dua kali |
| `isActive()` setelah lewat tanggal | `false` |
| `calculatePrice()` | `harga × durasi` |
| `extendMembership()` aktif vs kedaluwarsa | Tanggal berakhir dihitung dari titik yang benar |
| Refund | Status `REFUNDED`, membership `INACTIVE`; non-admin ditolak |
| Invoice untuk payment gagal | Ditolak |
| `export()` format tak dikenal | Ditolak dengan pesan jelas |
| `manageDataMember()` email duplikat | Ditolak |
| Member lain mengakses invoice | Ditolak |

- Target: semua test hijau sebelum centang; tanpa isu kritis SonarQube pada file modul ini di Fase 6.

## 9. Keputusan Default dan Catatan Teknologi

- **Pembayaran**: simulasi penuh. Tidak ada integrasi gateway nyata, tidak ada penyimpanan data kartu/rekening.
- **Mata uang**: mockup memakai `$`, tetapi aplikasi untuk pengguna Indonesia. Default **Rupiah**; format tampilan diatur di satu tempat.
- **Nama paket**: mockup tidak konsisten (Core/Prime/Signature di Gambar 3; Basic/Standard/Premium di Gambar 10). Default enum `BASIC`, `STANDARD`, `PREMIUM`; nama tampilan di UI bisa dipetakan. **Harga dan benefit di seed adalah placeholder** sampai tim memutuskan.
- **Ekspor invoice**: CSV dan TXT dulu; PDF hanya bila sisa waktu.

## 10. Pertanyaan Terbuka dan Penyimpangan dari Proposal

| # | Temuan | Keputusan default |
|---|--------|-------------------|
| 1 | Bab 2.5 menulis "`Invoice.export()` membuat Invoice", sedangkan class design: `Payment.generateInvoice(): Invoice` dan `Invoice.export(format): File` | `generateInvoice()` membuat entitas `Invoice`; `export(format)` menghasilkan file |
| 2 | `harga` dan `durasi` tidak didefinisikan satuannya | `harga` per bulan, `durasi` dalam bulan |
| 3 | Status membership tidak didefinisikan | `INACTIVE`, `ACTIVE`, `EXPIRED`; `SUSPENDED` opsional |
| 4 | Penyebutan metode pembayaran tidak spesifik | Strategi: `BANK_TRANSFER`, `E_WALLET`, `CARD` (simulasi) |
| 5 | Arti "hapus" pada `manageDataMember()` tidak jelas | Soft delete (nonaktifkan). Jika `Member` belum punya flag, minta Anggota 1 menambahkan |
| 6 | `Report` ada di realisasi `Exportable` dan Bab 2.2.5 menyebut admin mencetak laporan bulanan, tetapi `Report` tidak ada di daftar 16 class dan tidak dibagi ke anggota mana pun | Tanyakan ke tim siapa pemiliknya. Usul: Anggota 2 (dekat dengan data member/payment), versi minimal P2 |
| 7 | `Admin.viewAllMembers()` tidak disebut eksplisit di pembagian Anggota 2 | Anggota 2 mengisinya karena bagian dari alur data member |
| 8 | Proposal memakai `double` untuk uang | Tetap `double` jika tim sepakat; `BigDecimal` lebih aman |

Pertanyaan untuk tim (tulis jawabannya di sini setelah diputuskan):
- [ ] Siapa pemilik `Report` dan laporan bulanan admin?
- [ ] Harga, durasi, dan benefit tiap paket?
- [ ] Refund boleh sampai kapan (mis. hanya jika belum pernah check-in)?
- [ ] Apakah membership bisa dibeli lagi sebelum kedaluwarsa (perpanjang otomatis menambah masa aktif)?

## 11. Progress Log

Tambahkan satu baris per sesi, terbaru di bawah.

| Tanggal | Task | Status | Catatan / Keputusan |
|---------|------|--------|---------------------|
| 2026-12-26 | T0.1–T0.5 | selesai | Proyek Anggota 3 di `main` sudah jalan + terhubung MariaDB (deviasi driver #8 AGENTS.md); dikerjakan langsung di `main` atas keputusan pemilik (bukan branch baru). Package `contract`/`payment` dibuat + skema `db/schema-membership-payment.sql`. `User`/`Member`/`Admin` belum ada → stub di T1.9. |
| 2026-12-26 | T1.1–T1.5, T1.7 (+ strategi simulasi) | selesai | Interface `Verifiable`/`Exportable` (`model/contract`), entitas `Membership`/`Payment`/`Invoice` (komposisi cascade+orphanRemoval, tanpa setter status), 3 repository, strategi simulasi `BANK_TRANSFER`/`E_WALLET`/`CARD` deterministik via property. 20 test model+repository hijau. Berikutnya T1.6/T1.8 (jalur kritis). |
| 2026-12-26 | T1.6, T1.8, T1.9, T2.1 (+inti T2.3–T2.5 di service) | selesai | Katalog seed BASIC/STANDARD/PREMIUM, `MembershipService.isActive()` + `MembershipStatusAdapter` menggantikan stub Anggota 3 (ketat: tanpa record = tidak aktif; seed demo ACTIVE member-1/2 via `DemoMembershipSeeder`), port `MemberDirectory`+stub dan `CurrentUserProvider` dari SecurityContext, `PaymentService` (buat→proses→activate/extend+invoice, gagal tidak mengubah apa pun, idempoten). Env DB diganti nama `DB_URL/DB_USERNAME/DB_PASSWORD` agar tidak menimpa profil test H2 lewat relaxed binding. 26 test hijau termasuk regresi booking. Controller facade (T2.2/T2.6) menyusul batch berikut. |
| 2026-12-26 | T2.2–T2.6, T3.1–T3.6, T4.1–T4.3, T5.2–T5.3 | selesai | `MembershipController` (facade `pilihMembership`, bayar, riwayat, ekspor) dan `AdminMemberController` (facade `manageDataMember` tambah/ubah/nonaktifkan, `viewAllMembers` + pencarian/filter, refund khusus ADMIN, ekspor CSV/TXT) di atas port; `MembershipView` + `MemberManagementView` Vaadin dengan `@RolesAllowed` MEMBER/ADMIN, unduhan invoice, pesan error Bahasa Indonesia. Akun demo `admin-1` (ADMIN) ditambahkan ke `SecurityConfig` demo. 13 test batch ini hijau. Berikutnya integrasi penuh T5.1/T5.4. |
| 2026-12-26 | T5.4 selesai; T5.1 parsial | selesai sebagian | `MembershipToBookingIntegrationTest` hijau: booking ditolak sebelum aktif (adapter ketat) → pilih paket → bayar → ACTIVE + invoice → `Membership.verify()` true (kontrak check-in A1) → booking berhasil → chatbot membaca katalog asli (`StubGymInfoProvider.membershipPackages()` kini dari `MembershipCatalog`). T5.1 belum bisa penuh dicentang: stub `MemberDirectory` (class `Member`/`User` A1 belum ada) dan seed demo tetap ada sampai class asli tersedia. Berikutnya finalisasi T6/T7. |
| 2026-12-26 | T6.1, T6.3, T7.1–T7.3 | selesai (T6.2 belum) | Seluruh tabel aturan §8 ter-cover test (suite penuh hijau, lihat ringkasan sesi); bug temuan sendiri diperbaiki di batch masing-masing (isolasi env DB test, routing/katalog chatbot), belum ada laporan bug uji bersama. SonarQube (T6.2) belum: tidak ada server di mesin dev. Cleanup: tidak ada kode mati, TODO tersisa adalah penanda T5.1 yang disengaja. Dokumentasi: `docs/Modul-Anggota-2.md` + diagram di `docs/class-diagram.md` + akun admin di README. |

## 12. Definition of Done Modul Anggota 2

- [ ] Seluruh task T0–T7 tercentang
- [x] Alur ujung ke ujung: pilih paket → bayar → membership aktif → invoice terbuat → check-in dan booking berhasil
- [x] Pembayaran gagal tidak mengubah membership
- [x] Admin dapat tambah, ubah, hapus (nonaktifkan), dan melihat data member; non-admin ditolak
- [ ] `Verifiable` dan `Exportable` dipakai oleh semua class yang ditentukan proposal
- [x] Tidak ada data pembayaran sensitif yang diterima atau disimpan
- [ ] Semua stub diganti implementasi asli
- [ ] Semua test hijau; tidak ada isu kritis SonarQube di modul ini
- [x] Class diagram dan laporan diperbarui sesuai penyimpangan bagian 10
