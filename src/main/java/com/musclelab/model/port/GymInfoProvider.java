package com.musclelab.model.port;

import java.util.List;

/**
 * Port read-only ke data gym milik Anggota 2 dan 4 (kelas, jadwal,
 * paket membership, fasilitas) untuk knowledge base chatbot.
 * Stub data statis sementara pada T1.1; asli pada T6.1.
 * Kontrak read-only ini adalah lapis guardrail chatbot (AGENTS.md 7.3):
 * tidak ada method yang mengubah data.
 */
public interface GymInfoProvider {

    List<String> facilities();

    List<String> classes();

    List<String> scheduleInfo();

    List<String> membershipPackages();
}
