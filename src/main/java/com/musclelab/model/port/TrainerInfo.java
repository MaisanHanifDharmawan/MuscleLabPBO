package com.musclelab.model.port;

/** Gambaran trainer read-only untuk pilihan booking (nama + spesialisasi). */
public record TrainerInfo(String trainerId, String name, String specialization) {
}
