# Laporan Modul Anggota 2 — Membership, Pembayaran, dan Data Member (T7.3)

Dokumen ini adalah bagian laporan modul Anggota 2 sekaligus skenario demo.
Detail keputusan dan penyimpangan mengikuti `AGENTS2.md` §10; diagram kelas
aktual ada di `class-diagram.md` bagian Anggota 2.

## 1. Ringkasan fungsi

1. **Membership & pembayaran (simulasi)** — member melihat katalog paket,
   memilih paket (membership berstatus `INACTIVE`), lalu membayar dengan
   metode simulasi. Pembayaran sukses terverifikasi mengaktifkan membership
   (`activate()`) atau memperpanjangnya (`extendMembership()` bila sudah
   aktif) dan membuat `Invoice`. Pembayaran gagal tidak mengubah membership
   sama sekali dan tidak membuat invoice. Tidak ada data kartu/rekening/
   kredensial pembayaran asli yang diterima atau disimpan.
2. **Kontrak lintas modul** — `Verifiable` (`Membership`/`Payment`, dipakai
   check-in Anggota 1) dan `Exportable` (`Invoice`), serta
   `MembershipService.isActive(memberId)` yang dibuka untuk Anggota 1 dan
   Anggota 3 lewat adapter `MembershipStatusProvider` (ketat: tanpa record
   atau lewat `tanggalBerakhir` berarti tidak aktif).
3. **Admin data member** — admin melihat semua member dengan pencarian/
   filter dan ringkasan, menambah/mengubah data profil (email unik),
   menonaktifkan member (soft delete), dan me-refund pembayaran sukses
   (membership terkait kembali `INACTIVE`). Password member tidak pernah
   ditampilkan atau dikelola di modul ini.

## 2. Arsitektur singkat

| Lapis | Class | Tanggung jawab |
|-------|-------|----------------|
| View (Vaadin) | `MembershipView`, `MemberManagementView` | Pilih paket/bayar/riwayat/unduh invoice (member); tabel member + kelola + refund (admin) |
| Controller | `MembershipController`, `AdminMemberController` | Facade `Member.pilihMembership()` dan `Admin.manageDataMember()`/`viewAllMembers()` — class aslinya milik Anggota 1 |
| Service | `MembershipService`, `PaymentService`, `MembershipCatalog` | Katalog paket (seed), `isActive`, orkestrasi bayar (activate/extend + invoice), refund khusus ADMIN, ekspor milik sendiri |
| Model | `Membership`, `Payment`, `Invoice`, enum terkait | Encapsulation; transisi hanya lewat method aksi; komposisi `Payment ◆ Invoice` |
| Kontrak | `Verifiable`, `Exportable` (`model/contract`) | Dipakai lintas modul, ditarik paling awal (T1.1) |
| Payment | `PaymentMethodStrategy` + `BankTransferSimulation`/`EWalletSimulation`/`CardSimulation` | Simulasi deterministik via property `musclelab.payment.simulation-result` (`success`/`fail`) |

Port ke modul lain: `MemberDirectory` (stub `StubMemberDirectory` anggota
dummy di memori) dan `CurrentUserProvider` (dari `SecurityContext` config
demo). Keduanya bertanda `TODO(T5.1)`.

## 3. Aturan bisnis → bukti test

Seluruh tabel minimal `AGENTS2.md` §8 tercakup test (`mvn -q test`, H2):

| Aturan | Test utama |
|--------|-----------|
| Bayar sukses → ACTIVE + tanggal benar + invoice | `PaymentServiceTest#payNow_success...`, `MembershipControllerTest` |
| Bayar gagal → membership tetap, tanpa invoice | `PaymentFailureFlowTest` (konteks simulasi `fail`) |
| Bayar dua kali pada payment sama → idempoten | `PaymentServiceTest#pay_twiceOnSamePayment...`, `PaymentTest#processPayment_onSuccessPayment...` |
| `isActive()` setelah lewat tanggal → false | `MembershipTest#isActive_after...`, `MembershipServiceTest#isActive_expired...` |
| `calculatePrice()` = harga × durasi | `MembershipTest#calculatePrice...` |
| Extend aktif vs kedaluwarsa | `MembershipTest#extendMembership_whenStillActive/Expired...`, `PaymentServiceTest#payNow_renewal...` |
| Refund: REFUNDED + INACTIVE; non-admin ditolak | `PaymentServiceTest#refund_byAdmin...`, `AdminMemberControllerTest#refundPayment...` |
| Invoice untuk payment gagal → ditolak | `PaymentTest#generateInvoice_onlyForSuccess...` |
| `export()` format tak dikenal → ditolak jelas | `InvoiceTest#export_unknownFormat...` |
| `manageDataMember()` email duplikat → ditolak | `AdminMemberControllerTest#manageDataMember_duplicateEmail...` |
| Member lain mengakses invoice → ditolak | `PaymentServiceTest#exportMyInvoice_otherMembersInvoice...` |
| RBAC view ADMIN/MEMBER | `Anggota2ViewAccessTest`, `SecurityConfigTest` (akun `admin-1`) |
| Ujung ke ujung bayar→aktif→booking | `MembershipToBookingIntegrationTest` |

## 4. Menjalankan aplikasi

Prasyarat sama dengan modul Anggota 3 (JDK 21, Maven, MariaDB/MySQL
`musclelab`, env `DB_URL`/`DB_USERNAME`/`DB_PASSWORD` — lihat `README.md`).

```powershell
mvn -q test
mvn spring-boot:run   # http://localhost:8080
```

Akun demo tambahan modul ini: `admin-1` (ADMIN, env `DEMO_ADMIN_PASSWORD`
atau digenerate ke log). Akun `member-1`/`member-2` di-seed memiliki
membership STANDARD ACTIVE (`DemoMembershipSeeder`, dapat dimatikan dengan
`musclelab.demo.seed-memberships=false`) agar alur booking Anggota 3 tetap
bisa langsung didemokan; member baru selalu mulai dari belum aktif.

Simulasi pembayaran diatur lewat env `MUSCLELAB_PAYMENT_SIMULATION`
(`success` default / `fail`) — restart aplikasi setelah mengubahnya.

## 5. Skenario demo

1. **Login member baru** — belum ada akun member baru di demo config;
   gunakan `member-1` untuk jalur perpanjangan, atau naikkan
   `musclelab.demo.seed-memberships=false` dan login ulang untuk melihat
   member tanpa membership (booking akan ditolak “tidak aktif”).
2. Menu **Membership & Pembayaran** → **Pilih Paket** (mis. Basic) → pilih
   metode (mis. Transfer Bank) → **Bayar Sekarang** → sukses: status
   membership `ACTIVE`, tanggal berakhir bertambah, invoice muncul di
   tabel dan dapat diunduh (CSV/TXT).
3. Ulangi pembayaran yang sama tidak perlu dilakukan — pembayaran ulang
   pada payment SUCCESS yang sama bersifat idempoten (satu invoice).
4. Untuk melihat pembayaran gagal: restart dengan
   `MUSCLELAB_PAYMENT_SIMULATION=fail`, coba bayar lagi → pesan gagal,
   membership tidak berubah, tidak ada invoice baru.
5. **Booking**: buka menu Booking dan buat sesi — kini berhasil karena
   membership aktif (sebelum bayar akan ditolak).
6. **Logout**, login `admin-1` → **Kelola Member**: cari/filter member,
   ubah nama/email, nonaktifkan member uji, dan klik **Refund** pada
   pembayaran SUCCESS → status `REFUNDED`, membership member terkait
   kembali `INACTIVE`.
7. **Chatbot**: tanyakan `Paket membership apa saja?` → jawaban berasal
   dari katalog asli modul ini.

## 6. Batasan yang masih terbuka

- **T5.1 (sebagian)** — adapter `MembershipStatusProvider` dan katalog
  chatbot sudah memakai implementasi asli modul ini; yang masih stub
  adalah `MemberDirectory` (class `Member`/`User` Anggota 1 belum ada di
  repo) beserta seed demo. Ganti begitu class aslinya tersedia.
- **T6.2** — SonarQube belum dijalankan (tidak ada server di mesin dev);
  jalankan di lingkungan tim/CI bila tersedia.
- `CheckInRecord` Anggota 1 (pengguna `Verifiable` ketiga) belum ada;
  kontraknya sudah siap dan dibuktikan lewat `Membership.verify()` pada
  uji integrasi.
- Harga/benefit paket adalah placeholder (§9) sampai tim memutuskan;
  satu member saat ini maksimal satu membership (perpanjangan, bukan
  membership kedua), dan refund mengikuti aturan admin (§10 butir 3).
