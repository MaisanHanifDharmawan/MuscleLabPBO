# Progress Anggota 3 — Booking, Konfirmasi Sesi, dan AI Chatbot

## Sudah
1. Membuat class Booking, AIChatbot, dan Message.
2. Membuat alur booking: chooseTrainer() menampilkan trainer, bookPersonalTrainer() memeriksa membership aktif dan ketersediaan trainer, createBooking() menyimpan booking berstatus "pending", dan sistem menawarkan slot lain jika trainer tidak tersedia. (Berjalan lewat BookingController, menunggu class Member asli tim.)
3. Membuat alur konfirmasi sesi: viewTrainingSchedule() menampilkan daftar booking trainer, confirmTrainingSession() memanggil confirmBooking() sehingga status menjadi "confirmed", dan member melihat perubahannya di viewBookingHistory(). (Berjalan lewat TrainingController, menunggu class PersonalTrainer asli.)
4. Membuat alur chatbot: satu sesi AIChatbot per pembukaan chat, chatWithBot() mengirim pertanyaan ke processQuery(), chatbot menjawab lewat handleFAQ() / provideGymInfo() berdasarkan data gym lalu menyimpan percakapan sebagai Message, dan chatbot hanya memberi informasi tanpa mengubah data.
5. Membuat halaman web: pilih trainer dan booking, riwayat booking, konfirmasi sesi (trainer), dan chat.
6. Menerapkan konsep OOP yang menonjol: encapsulation status booking dan komposisi AIChatbot ◆ Message.

## Belum
1. Tidak ada.
