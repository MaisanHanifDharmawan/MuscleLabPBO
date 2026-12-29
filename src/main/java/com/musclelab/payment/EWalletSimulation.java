package com.musclelab.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Simulasi pembayaran lewat e-wallet (tanpa kredensial asli). */
@Component
public class EWalletSimulation implements PaymentMethodStrategy {

    private final boolean succeed;

    @Autowired
    public EWalletSimulation(
            @Value("${musclelab.payment.simulation-result:success}") String mode) {
        this(!"fail".equalsIgnoreCase(mode));
    }

    public EWalletSimulation(boolean succeed) {
        this.succeed = succeed;
    }

    @Override
    public String name() {
        return "E_WALLET";
    }

    @Override
    public boolean simulate(double amount) {
        return succeed && amount > 0;
    }
}
