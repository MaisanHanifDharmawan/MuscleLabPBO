package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.repository.GymClassRepository;
import com.musclelab.repository.ScheduleRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private final ScheduleRepository repository;
    private final GymClassRepository gymClassRepository;

    public ScheduleService(ScheduleRepository repository,
                           GymClassRepository gymClassRepository) {
        this.repository = repository;
        this.gymClassRepository = gymClassRepository;
    }

    public List<Schedule> findAll() {
        return repository.findAll();
    }

    public Optional<Schedule> findById(String scheduleId) {
        return repository.findById(scheduleId);
    }

    public List<Schedule> findByDate(LocalDate date) {
        return repository.findByScheduleDate(date);
    }

    public List<Schedule> findByClassId(String classId) {
        return repository.findByClassId(classId);
    }

    public Schedule save(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Jadwal wajib diisi.");
        }

        if (schedule.getClassId() == null
                || !gymClassRepository.existsById(schedule.getClassId())) {
            throw new IllegalArgumentException("Kelas gym tidak ditemukan.");
        }

        if (!schedule.createSchedule()) {
            throw new IllegalArgumentException(
                    "Tanggal dan jam wajib diisi, dan jam selesai "
                    + "harus setelah jam mulai.");
        }

        return repository.save(schedule);
    }
}