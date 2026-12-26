package com.musclelab.payment;

/**
 * Strategi simulasi metode pembayaran (AGENTS2.md 6.2, polymorphism).
 * Simulasi penuh: tidak ada data kartu/rekening/kredensial asli yang
 * diterima, diproses, atau disimpan (aturan #5). Hasil harus deterministik
 * sesuai mode konfigurasi {@code musclelab.payment.simulation-result}
 * ({@code success}/{@code fail}) agar test stabil dan demo bisa
 * menunjukkan kasus gagal.
 */
public interface PaymentMethodStrategy {

    String name();

    boolean simulate(double amount);
}
