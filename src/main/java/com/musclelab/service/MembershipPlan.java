package com.musclelab.service;

import com.musclelab.model.MembershipType;
import java.util.List;

/**
 * Satu paket membership di katalog (baca-saja, T1.6): nama tampilan,
 * harga per bulan, durasi (bulan), dan benefit.
 * Harga/benefit adalah placeholder sampai tim memutuskan (AGENTS2.md §9).
 */
public record MembershipPlan(
        MembershipType tipe,
        String nama,
        double hargaPerBulan,
        int durasiBulan,
        List<String> benefits) {

    public MembershipPlan {
        benefits = benefits == null ? List.of() : List.copyOf(benefits);
    }

    /** Harga total paket: harga per bulan × durasi. */
    public double totalPrice() {
        return hargaPerBulan * durasiBulan;
    }
}
