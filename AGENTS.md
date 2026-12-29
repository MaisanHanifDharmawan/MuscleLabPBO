# AGENTS.md — Modul Anggota 3: Booking, Konfirmasi Sesi, dan AI Chatbot

File ini adalah **instruksi kerja untuk AI agent** (dan acuan manusia) yang mengerjakan **modul Anggota 3** proyek MuscleLab.
Pengerjaan dilakukan **bertahap sesuai progress**: baca file ini di awal setiap sesi, kerjakan **task pertama yang belum dicentang**, lalu perbarui progress.

Konteks proyek ada di [`README.md`](./README.md). Sumber kebenaran desain: dokumen proposal (class diagram, Bab II).

---

## 0. Cara Memakai File Ini (Alur Tiap Sesi)

1. Baca bagian **1 (Progress Tracker)** dan **11 (Progress Log)**. Cari task `[ ]` paling atas yang dependensinya sudah terpenuhi.
2. Kerjakan **satu task** (atau satu kelompok kecil task berurutan) sampai **kriteria selesai**-nya terpenuhi.
3. Jalankan build dan test: `mvn -q test`. Jangan centang task jika build merah.
4. Centang task (`[x]`), tambah satu baris di **Progress Log** (tanggal, task, catatan, keputusan).
5. Jika menemukan hal yang tidak jelas atau menyimpang dari proposal, catat di bagian **10 (Pertanyaan Terbuka)**, ambil keputusan default yang aman, dan lanjut. Jangan berhenti hanya karena ambigu kecil.
6. Commit kecil dengan format `tipe(scope): ringkasan`, mis. `feat(booking): validasi membership aktif`.

Jangan mengerjakan beberapa fase sekaligus. Selesaikan, centang, baru lanjut.

---

## 1. Progress Tracker

Legenda: `[ ]` belum, `[~]` sedang dikerjakan, `[x]` selesai.
Kolom minggu mengikuti rencana waktu proposal.

### Fase 0 — Persiapan (Minggu 1)
- [x] **T0.1** Pastikan proyek Spring Boot jalan (`mvn spring-boot:run`) dan terhubung ke MySQL
- [x] **T0.2** Cek `pom.xml`: Spring Web, Spring Data JPA, MySQL driver, Spring Security, Vaadin, JUnit 5 + Mockito
- [x] **T0.3** Buat branch `feature/anggota-3-booking-chatbot`
- [x] **T0.4** Buat package kosong modul ini (bagian 4) dan skema tabel `bookings`, `ai_chatbots`, `messages`
- [x] **T0.5** Cek class milik anggota lain yang sudah ada (`User`, `Member`, `PersonalTrainer`, `Membership`, `Schedule`); catat mana yang belum ada → akan di-stub di T1.1

### Fase 1 — Model dan Repository (Minggu 2)
- [x] **T1.1** Buat *port interface* dan stub untuk dependensi (bagian 5)
- [x] **T1.2** Entitas `Booking` + `BookingStatus` (bagian 6.1)
- [x] **T1.3** Entitas `Message` (bagian 6.3)
- [x] **T1.4** Entitas `AIChatbot` (bagian 6.2)
- [x] **T1.5** `BookingRepository`, `MessageRepository`, `AIChatbotRepository`
- [x] **T1.6** Unit test model: transisi status booking, validasi `Message`

### Fase 2 — Alur Booking (Minggu 3)
- [x] **T2.1** `Booking.createBooking()` + validasi (membership aktif, trainer tersedia, tidak bentrok)
- [x] **T2.2** Tawarkan slot alternatif jika trainer tidak tersedia
- [x] **T2.3** Isi `Member.chooseTrainer()`, `Member.bookPersonalTrainer()`, `Member.viewBookingHistory()`
- [x] **T2.4** `Booking.cancelBooking()`, `rescheduleBooking()`, `updateStatus()`, `getBookingDetails()`
- [x] **T2.5** `BookingController` + unit test alur booking

### Fase 3 — Konfirmasi Sesi oleh Trainer (Minggu 4)
- [x] **T3.1** `Booking.confirmBooking()` (pending → confirmed) dengan validasi kepemilikan
- [x] **T3.2** Isi `PersonalTrainer.viewTrainingSchedule()` dan `PersonalTrainer.confirmTrainingSession()`
- [x] **T3.3** `TrainingController` + unit test alur konfirmasi
- [x] **T3.4** Pastikan member melihat perubahan status di `viewBookingHistory()`

### Fase 4 — AI Chatbot (Minggu 4–5)
- [x] **T4.1** Interface `AiEngine` + `RuleBasedAiEngine` (default, tanpa API key)
- [x] **T4.2** Pembangun knowledge base read-only dari data gym (kelas, jadwal, membership, fasilitas)
- [x] **T4.3** `AIChatbot.processQuery()`, `handleFAQ()`, `provideScheduleInfo()`, `provideMembershipInfo()`, `provideClassInfo()`
- [x] **T4.4** Guardrail: chatbot tidak mengubah data dan menolak permintaan booking/batal/ubah membership
- [x] **T4.5** `AIChatbot.saveConversation()` + `Member.chatWithBot()`; satu sesi per pembukaan chat
- [x] **T4.6** `chatbotController` + unit test (termasuk uji guardrail)
- [ ] **T4.7** (Opsional, P2) Implementasi `AiEngine` memakai LLM nyata lewat konfigurasi

### Fase 5 — Halaman Vaadin (Minggu 5)
- [x] **T5.1** `BookingView`: pilih trainer, tanggal/jam, catatan, konfirmasi booking (acuan Lampiran Gambar 5)
- [x] **T5.2** Riwayat booking member (status pending/confirmed/cancelled)
- [x] **T5.3** `TrainingScheduleView` untuk trainer: daftar sesi + tombol Confirm (acuan Gambar 12)
- [x] **T5.4** `chatbotView`: bubble chat, tombol saran cepat, input teks (acuan Gambar 13)

### Fase 6 — Integrasi dan Hak Akses (Minggu 6)
- [ ] **T6.1** Ganti semua stub (bagian 5) dengan implementasi asli milik Anggota 1, 2, 4
- [x] **T6.2** Role-based access: hanya `MEMBER` ke booking/chat, hanya `TRAINER` ke konfirmasi
- [x] **T6.3** Penanganan error dan pesan yang jelas di UI untuk semua penolakan validasi
- [x] **T6.4** Uji alur ujung ke ujung: login member → booking → login trainer → confirm → member lihat status

### Fase 7 — Pengujian dan Kualitas (Minggu 7)
- [x] **T7.1** Lengkapi unit test sampai semua aturan bisnis bagian 7 tercakup
- [ ] **T7.2** Jalankan SonarQube, perbaiki bug, code smell, dan isu keamanan di modul ini
- [x] **T7.3** Perbaiki bug hasil uji bersama

### Fase 8 — Finalisasi (Minggu 8)
- [x] **T8.1** Rapikan kode, hapus stub dan kode mati
- [x] **T8.2** Perbarui class diagram untuk semua penyimpangan (bagian 10)
- [x] **T8.3** Tulis bagian laporan/doku­men­tasi modul ini; siapkan skenario demo

---

## 2. Ruang Lingkup Modul

**Milik Anggota 3 (boleh dibuat dan diubah penuh):**
`Booking`, `AIChatbot`, `Message`, repository-nya, `BookingController`, `TrainingController`, `chatbotController`, `BookingView`, `TrainingScheduleView`, `chatbotView`.

**Method di class milik orang lain yang diisi Anggota 3** (kerangka class dibuat Anggota 1):
- `Member.chooseTrainer()`, `Member.bookPersonalTrainer()`, `Member.viewBookingHistory()`, `Member.chatWithBot()`
- `PersonalTrainer.viewTrainingSchedule()`, `PersonalTrainer.confirmTrainingSession()`

**Bukan milik Anggota 3 — jangan diubah** (kecuali sebatas yang disebut di atas):
`User`, `Admin`, `CheckInRecord`, `Membership`, `Payment`, `Invoice`, `GymClass`, `Schedule`, `TrainerAssignment`, konfigurasi keamanan global.
Jika butuh perubahan di sana, catat di Pertanyaan Terbuka dan minta pemiliknya, atau pakai port interface (bagian 5).

## 3. Aturan Bisnis Modul (dari Batasan Sistem Proposal)

1. Booking **hanya** jika membership member **aktif**.
2. Booking **hanya** jika jadwal trainer **tersedia** pada slot yang dipilih.
3. Jika trainer tidak tersedia → sistem menawarkan **slot lain**.
4. Booking baru berstatus `pending`.
5. Konfirmasi sesi **hanya** jika booking sudah dibuat member, masih `pending`, dan milik trainer yang mengonfirmasi.
6. Setelah dikonfirmasi, status menjadi `confirmed` dan terlihat di riwayat booking member.
7. Hak akses per peran, tidak lintas peran: member tidak boleh mengonfirmasi; trainer tidak boleh membuat booking atas nama member.
8. AI Chatbot: **hanya informasi** (fasilitas, program latihan, jadwal, paket membership) berdasarkan data gym. **Tidak boleh** mengubah booking, jadwal, atau membership.

## 4. Struktur Package (modul ini)

```
com.musclelab
├── model/
│   ├── Booking.java            // + BookingStatus (enum)
│   ├── AIChatbot.java
│   └── Message.java
├── model/port/                 // interface dependensi (bagian 5)
├── ai/
│   ├── AiEngine.java           // interface
│   ├── RuleBasedAiEngine.java  // default
│   └── KnowledgeBaseBuilder.java
├── repository/
│   ├── BookingRepository.java
│   ├── AIChatbotRepository.java
│   └── MessageRepository.java
├── controller/
│   ├── BookingController.java
│   ├── TrainingController.java
│   └── ChatbotController.java  // proposal menulis `chatbotController`
└── view/
    ├── BookingView.java
    ├── TrainingScheduleView.java
    └── ChatbotView.java        // proposal menulis `chatbotView`
```

Konvensi nama class mengikuti proposal sedapat mungkin. Nama Java idealnya `ChatbotController`/`ChatbotView` (PascalCase); catat jika berbeda dari proposal.

## 5. Dependensi pada Modul Lain: Pakai Port Interface

Modul ini bergantung pada hal yang dibuat anggota lain. Jangan menunggu: **kode terhadap interface kecil**, beri implementasi stub sementara, lalu ganti di T6.1.

| Port interface | Dibutuhkan untuk | Pemilik asli | Stub sementara |
|----------------|------------------|--------------|----------------|
| `MembershipStatusProvider.isActive(memberId): boolean` | Validasi booking | Anggota 2 (`Membership.isActive()`) | Mengembalikan `true` untuk member uji |
| `TrainerAvailabilityProvider.isAvailable(trainerId, date, time): boolean` dan `suggestSlots(trainerId, date): List<…>` | Validasi booking, slot alternatif | Anggota 1 (`PersonalTrainer.availability`) + Anggota 4 (`Schedule`) | Daftar slot tetap di memori |
| `TrainerDirectory.findAll()` / `findById()` | `chooseTrainer()` | Anggota 1 | Daftar trainer dummy |
| `GymInfoProvider` (kelas, jadwal, paket membership, fasilitas) | Knowledge base chatbot | Anggota 2 dan 4 | Data teks statis |

Aturan:
- Stub ada di `model/port` atau `src/test`, bertanda `// TODO(T6.1): ganti dengan implementasi asli`.
- Tidak boleh ada logika bisnis penting tersembunyi di stub.
- Saat anggota lain merge class aslinya, buat adapter tipis yang mengimplementasikan port tersebut.

## 6. Spesifikasi Class (dari Proposal)

Semua atribut **private** (encapsulation). Ubah state hanya lewat method publik.
Tipe `Date` boleh diganti `LocalDate`/`LocalDateTime` bila lebih cocok untuk JPA; catat penyimpangannya.

### 6.1 `Booking`

| Atribut | Tipe |
|---------|------|
| `bookingId` | String |
| `memberId` | String |
| `trainerId` | String |
| `sessionDate` | Date |
| `sessionTime` | String |
| `status` | String (disarankan `BookingStatus` enum: `PENDING`, `CONFIRMED`, `CANCELLED`) |
| `notes` | String |

Method: `createBooking(): boolean`, `confirmBooking(): boolean`, `cancelBooking(): boolean`, `updateStatus(status: String): void`, `rescheduleBooking(tanggalBaru: Date): boolean`, `getBookingDetails(): String`.

Transisi status yang diizinkan:
```
(baru) → PENDING → CONFIRMED
            │           │
            └──► CANCELLED ◄──┘
```
`CANCELLED` tidak bisa kembali. `CONFIRMED` tidak bisa kembali ke `PENDING`. Transisi tidak valid mengembalikan `false` atau melempar exception yang jelas (pilih satu, konsisten).
`updateStatus()` tidak boleh menjadi jalan pintas yang melewati aturan transisi.

### 6.2 `AIChatbot`

| Atribut | Tipe |
|---------|------|
| `chatbotId` | String |
| `sessionId` | String |
| `conversationHistory` | List\<Message\> |
| `knowledgeBase` | List\<String\> |

Method: `processQuery(query: String): String`, `provideScheduleInfo(): String`, `provideMembershipInfo(): String`, `provideClassInfo(): String`, `handleFAQ(pertanyaan: String): String`, `saveConversation(): void`.

Relasi: **komposisi** `AIChatbot ◆ Message (1 ke 0..*)` → `Message` hidup mengikuti `AIChatbot` (cascade ALL + orphanRemoval). `Member 1 — 0..* AIChatbot` (satu sesi per pembukaan chat).

### 6.3 `Message`

| Atribut | Tipe |
|---------|------|
| `messageId` | String |
| `senderId` | String (id member, atau konstanta untuk bot) |
| `content` | String |
| `timestamp` | Date |
| `messageType` | String (mis. `USER` / `BOT`) |

Method: `formatMessage(): String`, `validateMessage(): boolean` (konten tidak kosong, panjang wajar, `messageType` valid).

### 6.4 Method di class milik anggota lain (diisi Anggota 3)

| Method | Perilaku |
|--------|----------|
| `Member.chooseTrainer(trainerId): PersonalTrainer` | Tampilkan/ambil trainer terpilih |
| `Member.bookPersonalTrainer(trainerId, tanggal): Booking` | Cek membership aktif + ketersediaan trainer → `Booking.createBooking()`, status `pending` |
| `Member.viewBookingHistory(): List<Booking>` | Riwayat booking milik member sendiri |
| `Member.chatWithBot(pesan): String` | Kirim ke `AIChatbot.processQuery()` |
| `PersonalTrainer.viewTrainingSchedule(): List<Schedule>` | Sesi/booking milik trainer ini (pending dan confirmed) |
| `PersonalTrainer.confirmTrainingSession(bookingId): boolean` | Panggil `Booking.confirmBooking()` |

## 7. Alur Terperinci

### 7.1 Booking (Fase 2)

1. Member membuka halaman booking → `chooseTrainer()` menampilkan daftar trainer (nama, spesialisasi).
2. Member memilih trainer, tanggal, jam, catatan → `bookPersonalTrainer()`.
3. Validasi berurutan, berhenti di kegagalan pertama dengan pesan jelas:
   1. Member login dan berperan `MEMBER`
   2. `MembershipStatusProvider.isActive(memberId)` harus `true`
   3. Tanggal tidak di masa lalu; slot masuk akal
   4. `TrainerAvailabilityProvider.isAvailable(...)` harus `true`
   5. Tidak ada booking aktif lain (pending/confirmed) pada trainer + slot yang sama
4. Jika lolos → simpan `Booking` berstatus `PENDING`.
5. Jika trainer tidak tersedia → kembalikan hasil gagal **beserta** `suggestSlots()` agar UI menawarkan slot lain.

Bentuk hasil yang disarankan: objek hasil kecil (mis. `BookingResult { success, booking, message, alternativeSlots }`), bukan sekadar `boolean`, agar UI bisa menampilkan alasan dan alternatif. `Booking.createBooking(): boolean` tetap ada sesuai proposal.

### 7.2 Konfirmasi Sesi (Fase 3)

1. Trainer login → `viewTrainingSchedule()` menampilkan booking miliknya (pending ditandai tombol **Confirm**).
2. Klik Confirm → `confirmTrainingSession(bookingId)`.
3. Validasi: booking ada, milik trainer ini, status `PENDING`. Jika tidak → ditolak dengan pesan.
4. `Booking.confirmBooking()` → status `CONFIRMED`.
5. Member membuka `viewBookingHistory()` dan melihat status terbaru.

### 7.3 AI Chatbot (Fase 4)

1. Member membuka chat → buat satu `AIChatbot` baru (`sessionId` unik).
2. Member mengirim pesan → `Member.chatWithBot(pesan)` → `AIChatbot.processQuery(pesan)`.
3. `processQuery()` mengklasifikasi pertanyaan:
   - jadwal → `provideScheduleInfo()`
   - paket/harga membership → `provideMembershipInfo()`
   - kelas/program latihan → `provideClassInfo()`
   - pertanyaan umum/fasilitas → `handleFAQ()`
   - permintaan mengubah data (booking, batal, ubah/perpanjang membership) → **tolak sopan** dan arahkan ke menu yang sesuai
   - di luar cakupan → jawab bahwa chatbot hanya melayani info gym
4. Pesan member dan jawaban bot disimpan sebagai `Message` (`USER` / `BOT`) dalam `conversationHistory`.
5. `saveConversation()` menyimpan percakapan ke database.

Desain engine (abstraction + polymorphism):
```java
public interface AiEngine {
    String answer(String query, List<String> knowledgeBase, List<Message> history);
}
```
- `RuleBasedAiEngine` (default): pencocokan kata kunci pada `knowledgeBase`. Cukup untuk demo dan tes tanpa internet.
- `LlmAiEngine` (opsional, T4.7): memanggil layanan AI eksternal lewat konfigurasi.
`AIChatbot` bergantung pada `AiEngine`, bukan implementasi konkret.

**Guardrail wajib (T4.4):**
- `AIChatbot` dan `AiEngine` hanya menerima data **read-only** (DTO/string). Jangan beri akses repository yang bisa menulis.
- Dua lapis: (a) deteksi intent ubah-data di `processQuery()` sebelum ke engine, (b) instruksi sistem pada engine LLM.
- Isi `knowledgeBase` dari `KnowledgeBaseBuilder` yang membaca `GymInfoProvider`; jangan menaruh data pribadi member lain ke knowledge base.
- Tulis unit test: pesan seperti "batalkan booking saya" / "perpanjang membership" **tidak** mengubah data apa pun.

## 8. Standar Kode dan Pengujian

- Java 17, gaya Spring Boot. Satu tanggung jawab per class.
- Encapsulation: tanpa setter publik untuk `status`; ubah lewat method bernama aksi.
- Gunakan polymorphism lewat interface (`AiEngine`, port interface), bukan `switch` pada tipe.
- Validasi input di batas sistem (controller/service); logika aturan bisnis di model.
- Jangan log atau menyimpan password/API key. Konfigurasi rahasia lewat environment variable.
- Pesan error ke pengguna dalam bahasa Indonesia, jelas, tanpa stack trace.
- Tes: JUnit 5 + Mockito. Struktur `Given–When–Then`. Minimal untuk tiap aturan bisnis bagian 3:

| Aturan | Tes minimal |
|--------|-------------|
| Membership tidak aktif | Booking ditolak, tidak tersimpan |
| Trainer tidak tersedia | Ditolak + ada slot alternatif |
| Slot bentrok | Booking kedua ditolak |
| Konfirmasi oleh trainer lain | Ditolak |
| Konfirmasi booking non-pending | Ditolak |
| Transisi status tidak valid | Ditolak |
| Chatbot diminta ubah data | Data tidak berubah, jawaban menolak |
| `Message` kosong | `validateMessage()` false |

- Target: semua test hijau sebelum task dicentang; tidak ada isu kritis SonarQube pada file modul ini di Fase 7.

## 9. Keputusan Default dan Catatan Teknologi

- **AI engine**: proposal menulis "OpenCode" sebagai teknologi AI Chatbot, tetapi itu bukan layanan AI engine yang jelas untuk dipanggil dari aplikasi. Default di sini: `RuleBasedAiEngine` agar demo berjalan tanpa dependensi eksternal, dengan `LlmAiEngine` opsional. **Konfirmasi dengan tim** engine apa yang dipakai.
- **Cakupan jawaban chatbot**: batasan sistem menyebut hanya info gym (fasilitas, program latihan, jadwal, membership). Mockup Gambar 13 menampilkan saran latihan dan nutrisi. Default: ikuti batasan sistem; saran latihan umum dianggap bagian "program latihan" hanya jika bersumber dari data gym.
- **Pembayaran**: tidak relevan untuk modul ini; booking tidak memotong saldo/membayar.

## 10. Pertanyaan Terbuka dan Penyimpangan dari Proposal

Ketidakkonsistenan di proposal dan keputusan default (perbarui bila tim memutuskan lain; masukkan ke class diagram final di T8.2):

| # | Temuan | Keputusan default |
|---|--------|-------------------|
| 1 | Bab 2.5 menyebut `provideGymInfo()`, class `AIChatbot` (2.3.10) menyebut `provideScheduleInfo()`, `provideMembershipInfo()`, `provideClassInfo()` | Pakai tiga method di class design |
| 2 | `bookPersonalTrainer(trainerId, tanggal)` tidak memuat jam, padahal `Booking.sessionTime` ada | Tambah parameter jam (overload) dan catat |
| 3 | Penulisan `AIChatBot` vs `AIChatbot`, `chatbotView` vs `ChatbotView` | Pakai PascalCase Java: `AIChatbot`, `ChatbotView`, `ChatbotController` |
| 4 | `Booking` menyimpan `memberId`/`trainerId` sebagai String, bukan referensi objek | Ikuti proposal; boleh dipetakan `@ManyToOne` bila memudahkan JPA (catat) |
| 5 | Nilai `status` booking hanya disebut "pending" dan "confirmed" | Tambah `cancelled` (karena ada `cancelBooking()`) |
| 6 | `PersonalTrainer.viewTrainingSchedule()` mengembalikan `List<Schedule>`, sedangkan yang dikonfirmasi adalah `Booking` | Kembalikan daftar sesi booking milik trainer (DTO atau `List<Booking>`); catat |
| 7 | `Message.senderId` untuk bot tidak didefinisikan | Pakai konstanta `"BOT"`; `messageType` = `USER`/`BOT` |
| 8 | Service `MySQL80` terdaftar tetapi binernya tidak ada di disk; MariaDB 12.2 berjalan di port 3307 dengan password root tidak diketahui; datadir XAMPP korup (Aria checksum) | Dev lokal memakai instance MariaDB 12.2 baru (`C:\MuscleLabTools\mysql-data`, port 3306, proses manual) + MariaDB Connector/J, kredensial hanya via env var. Beralih ke MySQL asli cukup ganti driver + URL `jdbc:mysql://...` |
| 9 | Initializr sekarang hanya menawarkan Spring Boot 4.x, sedangkan pasangan Vaadin yang stabil untuk Boot 3.x masih dipakai; §8 menargetkan Java 17 | Scaffold manual dengan `pom.xml`: Spring Boot 3.3.5 + Vaadin 24.4.6, `java.version=21` (JDK 21 LTS di mesin dev). Test profil memakai H2 in-memory agar `mvn -q test` hijau tanpa DB lokal menyala; runtime tetap MariaDB/MySQL |
| 10 | Class anggota lain (`User`, `Member`, `PersonalTrainer`, `Membership`, `Schedule`) belum ada di repo (hasil T0.5) | Semua dependensi dibuat sebagai port interface + stub pada T1.1 (bagian 5), diganti implementasi asli di T6.1 |
| 11 | `Member.*`/`PersonalTrainer.*` (6.4) tidak dapat diisi karena class-nya milik Anggota 1 dan belum ada; §4 tidak mengenal package `service` | Method tersebut diimplementasikan sebagai facade bernama sama di `BookingController`/`TrainingController` di atas `BookingService`/`ChatbotService` (package baru `com.musclelab.service`). Logika bisnis tetap di service+model; TODO(T6.1) pindahkan facade ke class asli saat merge |
| 12 | Konfigurasi keamanan global milik Anggota 1 belum ada; tanpa itu RBAC T6.2 tidak bisa diverifikasi | `SecurityConfig` demo sementara di modul ini (`extends VaadinWebSecurity`, akun in-memory `member-1`=MEMBER, `trainer-1/2`=TRAINER, password dari env `DEMO_*_PASSWORD` atau digenerate ke log). Username = memberId/trainerId agar principal bisa dipakai untuk ownership check. TODO(T6.1): ganti dengan konfigurasi + `User` asli tim |

Pertanyaan untuk tim (tulis jawabannya di sini setelah diputuskan):
- [ ] Engine AI apa yang dipakai (rule-based saja, atau LLM tertentu)?
- [ ] Format slot booking: jam bebas atau slot tetap (mis. per 1 jam)?
- [ ] Apakah booking `CONFIRMED` boleh dibatalkan member? Batas waktunya?

## 11. Progress Log

Tambahkan satu baris per sesi, terbaru di bawah.

| Tanggal | Task | Status | Catatan / Keputusan |
|---------|------|--------|---------------------|
| 2026-12-20 | T0.1–T0.5 | selesai | Workspace awal hanya berisi AGENTS.md → scaffold manual Spring Boot 3.3.5 + Vaadin 24.4.6 (JDK 21 + Maven 3.9.9 global di `C:\MuscleLabTools`). DB dev: instance MariaDB 12.2 baru di `C:\MuscleLabTools\mysql-data` port 3306 (deviasi #8), database `musclelab` + user aplikasi via env var. Package §4 dibuat + skema acuan `db/schema-booking-chatbot.sql`. Class anggota lain belum ada → stub di T1.1 (#10). `mvn test` hijau (1 test), aplikasi terverifikasi jalan + terhubung DB. Berikutnya: T1.1. |
| 2026-12-20 | T1.1–T1.6 | selesai | Port + 4 stub (`model/port`, TODO T6.1), entitas `Booking`/`Message`/`AIChatbot` (komposisi cascade+orphanRemoval, transisi status ber-guard), 3 repository, test model+repository hijau (`mvn -q test`). `AiEngine`/`RuleBasedAiEngine`/`KnowledgeBaseBuilder` dibuat sekalian karena `AIChatbot` bergantung padanya (T4.1/T4.2 selesai lebih awal). Skema SQL: unique slot dihapus agar slot bisa dibooking ulang setelah cancel; bentrok dicegah service untuk status aktif saja. Berikutnya: Fase 2. |
| 2026-12-20 | T2.1–T3.4 | selesai | `BookingService` (validasi berurutan §7.1, `BookingResult` + slot alternatif, cancel/reschedule/confirm ber-ownership check server-side), facade `Member.*` di `BookingController` dan `PersonalTrainer.*` di `TrainingController` (deviasi #11). Test service+controller hijau: membership tidak aktif ditolak tidak tersimpan, trainer tidak tersedia + alternatif, slot bentrok, konfirmasi trainer lain/non-pending ditolak, riwayat member menampilkan CONFIRMED. Berikutnya: Fase 4 (sebagian sudah dibuat di Fase 1). |
| 2026-12-20 | T4.1–T4.6 | selesai | `ChatbotService` (satu sesi per pembukaan, rehidrasi knowledge base setelah reload) + `ChatbotController` facade `chatWithBot`, guardrail dua lapis teruji: intent ubah-data ditolak dan data booking tidak berubah, payload prompt-injection diperlakukan sebagai data. T4.7 (LLM nyata, opsional/P2) sengaja tidak dikerjakan — engine saat ini rule-based sesuai keputusan default §9. Berikutnya: Fase 5. |
| 2026-12-20 | T5.1–T5.4, T6.2–T6.4 | selesai | Semua view Vaadin jadi (`BookingView` form+alternatif+riwayat+batal, `TrainingScheduleView` Confirm, `ChatbotView` bubble+saran cepat, `LoginView`, menu di `MainView`). RBAC via `@RolesAllowed` + `SecurityConfig` demo extends `VaadinWebSecurity` (deviasi #12); error validasi tampil sebagai Notification Bahasa Indonesia tanpa stack trace. Smoke runtime vs MariaDB: `/login`=200, `/booking` anonim=302. Uji e2e `BookingFlowIntegrationTest` hijau. T6.1 BELUM selesai: class asli tim belum ada di repo, stub/adaptor tetap bertanda TODO(T6.1). Berikutnya: Fase 7–8. |
| 2026-12-20 | T7.1, T7.3, T8.1–T8.3 | selesai (T7.2 belum) | Matriks aturan bisnis §8 lengkap di test (55 test hijau: `mvn -B test` BUILD SUCCESS) + `ViewAccessAnnotationTest`. Bug temuan sendiri diperbaiki di fase masing-masing (routing fasilitas chatbot, konfigurasi `VaadinWebSecurity` 24.4); belum ada laporan bug uji bersama dari tim. Cleanup T8.1: tidak ada kode mati, semua TODO tersisa adalah penanda T6.1 yang disengaja. T8.2: `docs/class-diagram.md` (Mermaid, sesuai kode + deviasi #1–#12). T8.3: `docs/Modul-Anggota-3.md` + akun demo di README. **T7.2 belum dikerjakan**: tidak ada server SonarQube/Docker/token di mesin dev — jalankan di lingkungan tim/CI. **T6.1 & T4.7 tetap terbuka** (menunggu class asli tim / opsional LLM). |
| 2026-12-26 | T6.1 parsial (dari modul Anggota 2) | selesai sebagian | Stub `MembershipStatusProvider` Anggota 3 diganti adapter asli `MembershipStatusAdapter` → `MembershipService.isActive()` Anggota 2 (ketat + seed demo member-1/2 ACTIVE), dan paket chatbot kini dibaca dari katalog asli. T6.1 Anggota 3 tetap terbuka: stub trainer/gym-info (kelas/jadwal) dan class `Member`/`User` asli masih menunggu Anggota 1/4. |

## 12. Definition of Done Modul Anggota 3

- [ ] Seluruh task T0–T8 tercentang (T4.7 opsional)
- [x] Alur ujung ke ujung berjalan: member login → booking (pending) → trainer confirm → member melihat `confirmed`
- [x] Booking ditolak untuk membership tidak aktif, trainer tidak tersedia, dan slot bentrok
- [x] Chatbot menjawab info gym dan **tidak** pernah mengubah data
- [x] Hak akses per peran terverifikasi
- [ ] Semua stub sudah diganti implementasi asli
- [ ] Semua test hijau; tidak ada isu kritis SonarQube di modul ini
- [x] Class diagram dan laporan diperbarui sesuai penyimpangan bagian 10
