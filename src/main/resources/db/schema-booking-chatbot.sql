-- Skema acuan Fase 0 (T0.4) untuk modul Anggota 3, sesuai AGENTS.md bagian 6.
-- Entity JPA Fase 1 (Booking, AIChatbot, Message) harus cocok dengan skema ini;
-- file ini TIDAK dijalankan otomatis oleh Spring (hanya referensi/migrasi manual).

CREATE TABLE IF NOT EXISTS bookings (
    booking_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    member_id    VARCHAR(36)  NOT NULL,
    trainer_id   VARCHAR(36)  NOT NULL,
    session_date DATE         NOT NULL,
    session_time VARCHAR(10)  NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    notes        VARCHAR(255) NULL
);
-- Tidak ada UNIQUE pada (trainer_id, session_date, session_time) di level tabel:
-- slot yang sama boleh dibooking ulang setelah booking sebelumnya dibatalkan.
-- Pencegahan bentrok booking AKTIF (pending/confirmed) dilakukan di BookingService.

CREATE TABLE IF NOT EXISTS ai_chatbots (
    chatbot_id VARCHAR(36)  NOT NULL PRIMARY KEY,
    session_id VARCHAR(36)  NOT NULL UNIQUE,
    -- Relasi Member 1 -- 0..* AIChatbot (AGENTS.md 6.2); nullable agar sesi anonim tetap bisa disimpan.
    member_id  VARCHAR(36)  NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
-- knowledge_base adalah data runtime read-only (AGENTS.md 6.2/7.3), bukan kolom tabel.

CREATE TABLE IF NOT EXISTS messages (
    message_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    chatbot_id   VARCHAR(36)  NOT NULL,
    sender_id    VARCHAR(36)  NOT NULL,
    content      VARCHAR(1000) NOT NULL,
    timestamp    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    message_type VARCHAR(10)  NOT NULL,
    CONSTRAINT fk_messages_chatbot FOREIGN KEY (chatbot_id)
        REFERENCES ai_chatbots (chatbot_id) ON DELETE CASCADE
);
CREATE INDEX ix_messages_chatbot ON messages (chatbot_id);
