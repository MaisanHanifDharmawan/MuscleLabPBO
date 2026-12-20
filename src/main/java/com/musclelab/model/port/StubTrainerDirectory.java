package com.musclelab.model.port;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Stub sementara (T1.1).
 * TODO(T6.1): ganti dengan data trainer asli milik Anggota 1.
 */
@Component
public class StubTrainerDirectory implements TrainerDirectory {

    private static final List<TrainerInfo> TRAINERS = List.of(
            new TrainerInfo("trainer-1", "Adi Nugraha", "Latihan kekuatan"),
            new TrainerInfo("trainer-2", "Sari Wulandari", "Kardio dan kebugaran"),
            new TrainerInfo("trainer-3", "Budi Santoso", "Mobilitas dan pemulihan"));

    @Override
    public List<TrainerInfo> findAll() {
        return TRAINERS;
    }

    @Override
    public Optional<TrainerInfo> findById(String trainerId) {
        return TRAINERS.stream()
                .filter(t -> t.trainerId().equals(trainerId))
                .findFirst();
    }
}
