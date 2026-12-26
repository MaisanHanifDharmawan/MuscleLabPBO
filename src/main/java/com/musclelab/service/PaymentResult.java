package com.musclelab.service;

import com.musclelab.model.Payment;

/** Hasil operasi pembayaran/service: sukses/tidak, payment terkait, pesan Bahasa Indonesia untuk UI. */
public record PaymentResult(boolean success, Payment payment, String message) {

    public static PaymentResult success(Payment payment, String message) {
        return new PaymentResult(true, payment, message);
    }

    public static PaymentResult failure(Payment payment, String message) {
        return new PaymentResult(false, payment, message);
    }
}
