package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.ScheduleRepository;
import com.musclelab.repository.TrainerAssignmentRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class TrainerAssignmentService {

    private final TrainerAssignmentRepository repository;
    private final ScheduleRepository scheduleRepository;

    public TrainerAssignmentService(
            TrainerAssignmentRepository repository,
            ScheduleRepository scheduleRepository) {
        this.repository = repository;
        this.scheduleRepository = scheduleRepository;
    }

    public List<TrainerAssignment> findAll() {
        return repository.findAll();
    }

    public Optional<TrainerAssignment> findById(String assignmentId) {
        return repository.findById(assignmentId);
    }

    public List<TrainerAssignment> findByScheduleId(String scheduleId) {
        return repository.findByScheduleId(scheduleId);
    }

    public List<TrainerAssignment> findByTrainerId(String trainerId) {
        return repository.findByTrainerId(trainerId);
    }

    public TrainerAssignment save(TrainerAssignment assignment) {
        if (assignment == null) {
            throw new IllegalArgumentException("Assignment tidak boleh null.");
        }

        if (!assignment.createAssignment()) {
            throw new IllegalArgumentException(
                    "Schedule ID dan trainer ID wajib diisi.");
        }

        Schedule target = scheduleRepository
                .findById(assignment.getScheduleId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jadwal tidak ditemukan."));

        for (TrainerAssignment existing :
                repository.findByTrainerId(assignment.getTrainerId())) {

            if (assignment.getAssignmentId()
                    .equals(existing.getAssignmentId())) {
                continue;
            }

            Schedule other = scheduleRepository
                    .findById(existing.getScheduleId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Jadwal penugasan sebelumnya tidak ditemukan."));

            boolean sameDate = target.getScheduleDate()
                    .equals(other.getScheduleDate());

            boolean overlap = target.getStartTime()
                    .isBefore(other.getEndTime())
                    && target.getEndTime()
                    .isAfter(other.getStartTime());

            if (sameDate && overlap) {
                throw new IllegalArgumentException(
                        "Trainer sudah memiliki penugasan "
                        + "pada waktu yang bentrok.");
            }
        }

        return repository.save(assignment);
    }
}