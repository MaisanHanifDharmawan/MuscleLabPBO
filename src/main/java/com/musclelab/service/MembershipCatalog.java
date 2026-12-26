package com.musclelab.service;

import com.musclelab.model.MembershipType;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Katalog paket membership (seed data awal, T1.6).
 * Disediakan sebagai kontrak baca untuk modul lain (§5: chatbot Anggota 3
 * dapat membaca paket dari sini; tanpa data pribadi apa pun).
 */
@Component
public class MembershipCatalog {

    private static final List<MembershipPlan> PLANS = List.of(
            new MembershipPlan(MembershipType.BASIC, "Basic", 200_000, 1,
                    List.of("Akses area gym")),
            new MembershipPlan(MembershipType.STANDARD, "Standard", 300_000, 6,
                    List.of("Akses semua fasilitas", "Ikut semua kelas grup")),
            new MembershipPlan(MembershipType.PREMIUM, "Premium", 500_000, 12,
                    List.of("Akses semua fasilitas", "Ikut semua kelas grup", "2 sesi personal trainer")));

    public List<MembershipPlan> listPlans() {
        return PLANS;
    }

    public Optional<MembershipPlan> findByType(MembershipType tipe) {
        return PLANS.stream().filter(p -> p.tipe() == tipe).findFirst();
    }
}
