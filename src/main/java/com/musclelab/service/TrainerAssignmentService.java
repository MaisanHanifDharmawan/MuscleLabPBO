package com.musclelab.service;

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

        if (!scheduleRepository.existsById(assignment.getScheduleId())) {
            throw new IllegalArgumentException("Jadwal tidak ditemukan.");
        }

        return repository.save(assignment);
    }
}