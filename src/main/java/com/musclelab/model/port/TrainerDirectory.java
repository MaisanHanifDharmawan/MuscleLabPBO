package com.musclelab.model.port;

import java.util.List;
import java.util.Optional;

/**
 * Port ke modul Anggota 1 untuk daftar personal trainer ({@code chooseTrainer()}).
 * Stub sementara pada T1.1; asli pada T6.1.
 */
public interface TrainerDirectory {

    List<TrainerInfo> findAll();

    Optional<TrainerInfo> findById(String trainerId);
}
