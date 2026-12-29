-- Skema acuan Fase 0 (T0.4) modul Anggota 2 sesuai AGENTS2.md bagian 6.
-- Entity JPA (Membership, Payment, Invoice) harus cocok dengan skema ini;
-- file ini TIDAK dijalankan otomatis oleh Spring (referensi/migrasi manual).

CREATE TABLE IF NOT EXISTS memberships (
    membership_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    member_id       VARCHAR(36)  NOT NULL UNIQUE,
    tipe_membership VARCHAR(20)  NOT NULL,
    harga           DOUBLE       NOT NULL,
    durasi          INT          NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'INACTIVE',
    tanggal_mulai   DATE         NULL,
    tanggal_berakhir DATE        NULL
);

CREATE TABLE IF NOT EXISTS membership_benefits (
    membership_id VARCHAR(36) NOT NULL,
    benefit       VARCHAR(255) NULL,
    CONSTRAINT fk_membership_benefits FOREIGN KEY (membership_id)
        REFERENCES memberships (membership_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id     VARCHAR(36)  NOT NULL PRIMARY KEY,
    member_id      VARCHAR(36)  NOT NULL,
    membership_id  VARCHAR(36)  NOT NULL,
    amount         DOUBLE       NOT NULL,
    payment_date   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(30)  NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_payments_membership FOREIGN KEY (membership_id)
        REFERENCES memberships (membership_id)
);
CREATE INDEX ix_payments_member ON payments (member_id);

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id   VARCHAR(36) NOT NULL PRIMARY KEY,
    payment_id   VARCHAR(36) NOT NULL UNIQUE,
    invoice_date TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DOUBLE      NOT NULL,
    CONSTRAINT fk_invoices_payment FOREIGN KEY (payment_id)
        REFERENCES payments (payment_id) ON DELETE CASCADE
);
