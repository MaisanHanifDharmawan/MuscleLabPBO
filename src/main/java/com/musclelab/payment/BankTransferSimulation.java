package com.musclelab.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Simulasi pembayaran lewat transfer bank (tanpa data rekening asli). */
@Component
public class BankTransferSimulation implements PaymentMethodStrategy {

    private final boolean succeed;

    @Autowired
    public BankTransferSimulation(
            @Value("${musclelab.payment.simulation-result:success}") String mode) {
        this(!"fail".equalsIgnoreCase(mode));
    }

    public BankTransferSimulation(boolean succeed) {
        this.succeed = succeed;
    }

    @Override
    public String name() {
        return "BANK_TRANSFER";
    }

    @Override
    public boolean simulate(double amount) {
        return succeed && amount > 0;
    }
}
