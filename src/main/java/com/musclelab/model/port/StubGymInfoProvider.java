package com.musclelab.model.port;

import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Stub sementara (T1.1) berisi data teks gym statis untuk knowledge base chatbot.
 * TODO(T6.1): ganti dengan data asli milik Anggota 2 dan 4 (kelas, jadwal, membership).
 */
@Component
public class StubGymInfoProvider implements GymInfoProvider {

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
        return List.of(
                "Membership Bulanan: Rp300.000 per bulan, akses semua fasilitas",
                "Membership Tahunan: Rp3.000.000 per tahun, akses semua fasilitas dan 2 sesi personal trainer",
                "Membership Pelajar: Rp200.000 per bulan dengan kartu pelajar aktif");
    }
}
