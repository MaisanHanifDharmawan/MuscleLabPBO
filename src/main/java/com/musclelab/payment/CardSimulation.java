package com.musclelab.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Simulasi pembayaran kartu — simulasi saja, tanpa nomor kartu apa pun. */
@Component
public class CardSimulation implements PaymentMethodStrategy {

    private final boolean succeed;

    @Autowired
    public CardSimulation(
            @Value("${musclelab.payment.simulation-result:success}") String mode) {
        this(!"fail".equalsIgnoreCase(mode));
    }

    public CardSimulation(boolean succeed) {
        this.succeed = succeed;
    }

    @Override
    public String name() {
        return "CARD";
    }

    @Override
    public boolean simulate(double amount) {
        return succeed && amount > 0;
    }
}
