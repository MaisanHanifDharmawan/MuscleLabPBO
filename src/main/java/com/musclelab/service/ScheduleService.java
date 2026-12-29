package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.GymClassRepository;
import com.musclelab.repository.ScheduleRepository;
import com.musclelab.repository.TrainerAssignmentRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleService {

    private final ScheduleRepository repository;
    private final GymClassRepository gymClassRepository;
    private final TrainerAssignmentRepository assignmentRepository;

    public ScheduleService(
            ScheduleRepository repository,
            GymClassRepository gymClassRepository,
            TrainerAssignmentRepository assignmentRepository) {
        this.repository = repository;
        this.gymClassRepository = gymClassRepository;
        this.assignmentRepository = assignmentRepository;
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

    @Transactional
    public Schedule save(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException(
                    "Schedule tidak boleh null");
        }

        validateScheduleData(
                schedule.getClassId(),
                schedule.getScheduleDate(),
                schedule.getStartTime(),
                schedule.getEndTime());

        if (!schedule.createSchedule()) {
            throw new IllegalArgumentException(
                    "Data schedule tidak valid");
        }

        validateClassConflict(
                schedule, schedule.getScheduleId());

        validateTrainerConflict(
                schedule, schedule.getScheduleId());

        return repository.save(schedule);
    }

    @Transactional
    public Schedule update(
            String scheduleId,
            String classId,
            LocalDate scheduleDate,
            LocalTime startTime,
            LocalTime endTime) {

        if (scheduleId == null || scheduleId.isBlank()) {
            throw new IllegalArgumentException(
                    "ID schedule tidak boleh kosong");
        }

        Schedule existing = repository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Schedule tidak ditemukan"));

        validateScheduleData(
                classId, scheduleDate, startTime, endTime);

        // Data sementara, belum mengubah entity dari database.
        Schedule proposed = new Schedule(
                classId, scheduleDate, startTime, endTime);

        validateClassConflict(proposed, scheduleId);
        validateTrainerConflict(proposed, scheduleId);

        // Ubah entity asli hanya setelah semua validasi lolos.
        if (!existing.updateSchedule(
                classId, scheduleDate, startTime, endTime)) {
            throw new IllegalArgumentException(
                    "Data schedule tidak valid");
        }

        return repository.save(existing);
    }

    private void validateScheduleData(
            String classId,
            LocalDate scheduleDate,
            LocalTime startTime,
            LocalTime endTime) {

        if (classId == null
                || classId.isBlank()
                || !gymClassRepository.existsById(classId)) {
            throw new IllegalArgumentException(
                    "Class tidak ditemukan");
        }

        if (scheduleDate == null) {
            throw new IllegalArgumentException(
                    "Tanggal schedule tidak boleh kosong");
        }

        if (startTime == null
                || endTime == null
                || !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(
                    "Jam mulai harus sebelum jam selesai");
        }
    }

    private void validateClassConflict(
            Schedule proposed, String scheduleId) {

        List<Schedule> existingSchedules =
                repository.findByClassId(proposed.getClassId());

        for (Schedule existing : existingSchedules) {
            if (scheduleId != null
                    && scheduleId.equals(existing.getScheduleId())) {
                continue;
            }

            if (isOverlapping(proposed, existing)) {
                throw new IllegalArgumentException(
                        "Jadwal kelas bentrok dengan jadwal lain");
            }
        }
    }

    private void validateTrainerConflict(
            Schedule proposed, String scheduleId) {

        if (scheduleId == null || scheduleId.isBlank()) {
            return;
        }

        List<TrainerAssignment> assignedTrainers =
                assignmentRepository.findByScheduleId(scheduleId);

        for (TrainerAssignment assigned : assignedTrainers) {
            List<TrainerAssignment> trainerAssignments =
                    assignmentRepository.findByTrainerId(
                            assigned.getTrainerId());

            for (TrainerAssignment other : trainerAssignments) {
                if (scheduleId.equals(other.getScheduleId())) {
                    continue;
                }

                Optional<Schedule> otherSchedule =
                        repository.findById(other.getScheduleId());

                if (otherSchedule.isPresent()
                        && isOverlapping(
                                proposed, otherSchedule.get())) {
                    throw new IllegalArgumentException(
                            "Jadwal trainer bentrok dengan jadwal lain");
                }
            }
        }
    }

    private boolean isOverlapping(
            Schedule first, Schedule second) {
        return first.getScheduleDate()
                        .equals(second.getScheduleDate())
                && first.getStartTime()
                        .isBefore(second.getEndTime())
                && first.getEndTime()
                        .isAfter(second.getStartTime());
    }
}