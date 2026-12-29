package com.musclelab.model.port;

import com.musclelab.service.MembershipCatalog;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Data teks gym untuk knowledge base chatbot. Paket membership kini dibaca
 * dari katalog asli Anggota 2 ({@link MembershipCatalog}); fasilitas, kelas,
 * dan jadwal masih stub statis.
 * TODO(T6.1 Anggota 3): ganti kelas/jadwal dengan data asli Anggota 4.
 */
@Component
public class StubGymInfoProvider implements GymInfoProvider {

    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private final MembershipCatalog membershipCatalog;

    public StubGymInfoProvider() {
        this(new MembershipCatalog());
    }

    public StubGymInfoProvider(MembershipCatalog membershipCatalog) {
        this.membershipCatalog = membershipCatalog;
    }

    @Override
    public List<String> facilities() {
        return List.of(
                "Area latihan beban dengan rack, dumbbell, dan mesin cable",
                "Area kardio dengan treadmill, sepeda statis, dan elliptical",
                "Studio kelas untuk yoga, HIIT, dan zumba",
                "Ruang loker dan kamar mandi",
                "Kafe kecil dengan minuman dan camilan sehat");
    }

    @Override
    public List<String> classes() {
        return List.of(
                "Yoga - Senin dan Rabu pukul 07:00-08:00 di Studio A",
                "HIIT - Selasa dan Kamis pukul 18:00-19:00 di Studio A",
                "Zumba - Jumat pukul 19:00-20:00 di Studio B",
                "Latihan kekuatan dasar - Sabtu pukul 09:00-10:00 di Area Beban");
    }

    @Override
    public List<String> scheduleInfo() {
        return List.of(
                "Gym buka Senin-Jumat pukul 06:00-21:00",
                "Gym buka Sabtu pukul 07:00-20:00 dan Minggu pukul 08:00-17:00",
                "Personal trainer tersedia pukul 07:00-20:00 per jam, sesuai ketersediaan");
    }

    @Override
    public List<String> membershipPackages() {
        return membershipCatalog.listPlans().stream()
                .map(plan -> "Membership " + plan.nama() + ": " + RUPIAH.format(plan.hargaPerBulan())
                        + " per bulan selama " + plan.durasiBulan() + " bulan ("
                        + String.join(", ", plan.benefits()) + ")")
                .toList();
    }
}
