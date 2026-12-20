package com.musclelab.model.port;

import java.time.LocalDate;
import java.util.List;

/**
 * Port ke modul Anggota 1 ({@code PersonalTrainer.availability}) dan
 * Anggota 4 ({@code Schedule}). Stub sementara pada T1.1; asli pada T6.1.
 */
public interface TrainerAvailabilityProvider {

    boolean isAvailable(String trainerId, LocalDate date, String time);

    List<TimeSlot> suggestSlots(String trainerId, LocalDate date);
}
