package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "personal_trainers")
public class PersonalTrainer extends User {

    @Column(name = "trainer_code", nullable = false, unique = true)
    private String trainerId; // kode bisnis, dipakai login "Trainer ID"

    private String namaTrainer;

    private String spesialisasi;

    @ElementCollection
    private List<LocalDateTime> availability = new ArrayList<>();

    protected PersonalTrainer() {
    }

    public PersonalTrainer(String namaTrainer, String spesialisasi, String username, String email, String nomorTelepon) {
        this("TRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                namaTrainer, spesialisasi, username, email, nomorTelepon);
    }

    /** Dengan ID bisnis eksplisit (data demo, mis. "trainer-1"). */
    public PersonalTrainer(String trainerId, String namaTrainer, String spesialisasi,
                           String username, String email, String nomorTelepon) {
        super(username, email, nomorTelepon);
        this.trainerId = trainerId;
        this.namaTrainer = namaTrainer;
        this.spesialisasi = spesialisasi;
    }

    @Override
    public boolean login() {
        return trainerId != null && !isBlank(getPassword());
    }

    @Override
    public Role getRole() {
        return Role.TRAINER;
    }

    @Override
    public List<Schedule> viewSchedule() {
        return new ArrayList<>(); // TODO Anggota 4: jadwal yang dijalankan trainer
    }

    public void updateAvailability(List<LocalDateTime> slot) {
        availability.clear();
        if (slot != null) {
            availability.addAll(slot);
        }
    }

    // ---- Kerangka method milik modul lain ----
    public List<Schedule> viewTrainingSchedule() {
        throw new UnsupportedOperationException("TODO Anggota 3/4");
    }

    public boolean confirmTrainingSession(String bookingId) {
        throw new UnsupportedOperationException("TODO Anggota 3");
    }

    public String getTrainerId() {
        return trainerId;
    }

    public String getNamaTrainer() {
        return namaTrainer;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public List<LocalDateTime> getAvailability() {
        return Collections.unmodifiableList(availability);
    }
}
