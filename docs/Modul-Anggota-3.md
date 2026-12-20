# Laporan Modul Anggota 3 — Booking, Konfirmasi Sesi, dan AI Chatbot (T8.3)

Dokumen ini adalah bagian laporan modul Anggota 3 sekaligus skenario demo.
Detail keputusan dan penyimpangan selalu mengikuti `AGENTS.md` §10 (sumber
kebenaran) dan diagram aktual ada di `class-diagram.md`.

## 1. Ringkasan fungsi

Modul ini menyediakan tiga alur:

1. **Booking sesi personal trainer** — member memilih trainer, tanggal, dan
   jam. Sistem memvalidasi membership aktif, ketersediaan trainer, dan
   bentrok slot secara berurutan; penolakan diberi pesan yang jelas dan,
   untuk slot tidak tersedia/bentrok, disertai saran slot alternatif.
   Booking baru berstatus `PENDING`.
2. **Konfirmasi sesi oleh trainer** — trainer melihat jadwal sesinya dan
   mengonfirmasi booking `PENDING` miliknya; status menjadi `CONFIRMED`
   dan terlihat di riwayat booking member.
3. **AI Chatbot informasi gym** — menjawab jadwal, paket membership, program
   latihan/kelas, dan fasilitas dari knowledge base read-only. Chatbot
   **menolak** semua permintaan mengubah data (booking, batal, ubah/
   perpanjang membership) dan diarahkan ke menu yang benar.

## 2. Arsitektur singkat

| Lapis | Class | Tanggung jawab |
|-------|-------|----------------|
| View (Vaadin) | `BookingView`, `TrainingScheduleView`, `ChatbotView`, `LoginView`, `MainView` | Form, grid riwayat/jadwal, bubble chat; menampilkan pesan error Bahasa Indonesia tanpa stack trace |
| Controller | `BookingController`, `TrainingController`, `ChatbotController` | Facade bernama method proposal (`chooseTrainer`, `bookPersonalTrainer`, `viewBookingHistory`, `confirmTrainingSession`, `chatWithBot`) — lihat deviasi #11 |
| Service | `BookingService`, `ChatbotService` | Validasi berurutan §7.1, kepemilikan server-side, hasil `BookingResult` (sukses/pesan/alternatif), sesi chatbot |
| Model | `Booking` (+`BookingStatus`), `AIChatbot`, `Message` | Encapsulation, transisi status ber-guard, komposisi `AIChatbot ◆ Message` |
| AI | `AiEngine`, `RuleBasedAiEngine`, `KnowledgeBaseBuilder` | Abstraction + polymorphism; engine hanya menerima data read-only |
| Port | `MembershipStatusProvider`, `TrainerAvailabilityProvider`, `TrainerDirectory`, `GymInfoProvider` | Dependensi ke modul anggota lain; saat ini stub TODO(T6.1) |

## 3. Aturan bisnis → bukti test

Setiap aturan di `AGENTS.md` §3/§8 tercakup unit/integration test
(`mvn -q test`, profil test memakai H2 in-memory):

| Aturan | Test utama |
|--------|-----------|
| Membership tidak aktif → ditolak, tidak tersimpan | `BookingServiceTest#createBooking_inactiveMembership...`, `BookingControllerTest` |
| Trainer tidak tersedia → ditolak + slot alternatif | `BookingServiceTest#createBooking_trainerUnavailable...` |
| Slot bentrok → booking kedua ditolak | `BookingServiceTest#createBooking_conflictingActiveSlot...` |
| Konfirmasi oleh trainer lain → ditolak | `BookingServiceTest#confirmBooking_byOwningTrainer...`, `TrainingControllerTest` |
| Konfirmasi booking non-pending → ditolak | `BookingServiceTest#confirmBooking...` (confirm kedua) |
| Transisi status tidak valid → ditolak | `BookingTest#updateStatus...`, `cancelBooking...` |
| Chatbot diminta ubah data → data tetap, jawaban menolak | `ChatbotServiceTest#chatWithBot_changeDataRequest...`, `BookingFlowIntegrationTest` |
| `Message` kosong → `validateMessage()` false | `MessageTest#validateMessage_blankOrEmpty...` |
| Hak akses peran per view | `ViewAccessAnnotationTest`, `SecurityConfigTest`, smoke `/login`=200 & `/booking` anonim=302 |
| Alur ujung ke ujung | `BookingFlowIntegrationTest` (member booking → trainer confirm → member melihat CONFIRMED) |

## 4. Menjalankan aplikasi

Prasyarat: JDK 21, Maven 3.9+, MariaDB/MySQL lokal dengan database
`musclelab` (lihat `README.md`). Kredensial hanya lewat environment variable
`SPRING_DATASOURCE_*`. Catatan mesin dev saat ini: service MySQL80 binernya
tidak ada, sehingga dipakai instance MariaDB 12.2 manual
`C:\MuscleLabTools\mysql-data` port 3306 (deviasi #8 di `AGENTS.md`).

```powershell
mvn -q test
mvn spring-boot:run   # http://localhost:8080
```

Akun demo (Fase 6, username = id bisnis):

| Username | Peran | Password |
|----------|-------|----------|
| `member-1` | MEMBER | env `DEMO_MEMBER_PASSWORD`, atau digenerate ke log startup |
| `trainer-1`, `trainer-2` | TRAINER | env `DEMO_TRAINER_PASSWORD`, atau digenerate ke log startup |

## 5. Skenario demo

1. **Login member** (`member-1`) → menu **Booking**.
2. Pilih **Sari Wulandari (trainer-2)**, besok pukul **10:00** → muncul pesan
   trainer tidak tersedia **beserta tombol slot alternatif** (stub: trainer-2
   selalu penuh jam 10:00). Klik salah satu slot alternatif.
3. Pilih **Adi Nugraha (trainer-1)**, besok 10:00, isi catatan → **Buat Booking**
   → sukses berstatus `PENDING` dan muncul di **Riwayat Booking Saya**.
   Coba booking slot yang sama sekali lagi → ditolak bentrok + alternatif.
4. **Logout**, login trainer **trainer-2** (`trainer-2`) → menu Jadwal Training
   kosong untuk booking Adi. Login **trainer-1** → sesi `PENDING` terlihat →
   klik **Confirm** → status `CONFIRMED`.
5. Kembali login `member-1` → riwayat menunjukkan `CONFIRMED`.
6. Menu **Chatbot**: tanyakan `Paket membership apa saja?`, `Kelas yoga kapan?`,
   `Fasilitas apa saja?` → jawaban dari data gym. Lalu ketik
   `Batalkan booking saya` → chatbot **menolak sopan** dan booking tidak berubah
   (cek riwayat; status tetap `CONFIRMED`).

## 6. Batasan yang masih terbuka

- **T6.1** — stub port dan `SecurityConfig` demo diganti implementasi +
  konfigurasi asli tim segera setelah class Anggota 1/2/4 tersedia di repo.
- **T7.2** — SonarQube belum dijalankan (tidak ada server di mesin dev);
  jalankan di lingkungan tim/CI bila tersedia. Sampai saat itu kualitas
  dijaga lewat test dan review manual.
- **T4.7 (opsional)** — `LlmAiEngine` nyata belum dibuat; engine saat ini
  rule-based sesuai keputusan default `AGENTS.md` §9. Interface `AiEngine`
  sudah siap untuk implementasi LLM tanpa mengubah `AIChatbot`.
- Keputusan tim yang masih terbuka di `AGENTS.md` §10: engine AI final,
  format slot (saat ini per jam dari stub), dan apakah `CONFIRMED` boleh
  dibatalkan member (saat ini boleh, mengikuti diagram §6.1).
