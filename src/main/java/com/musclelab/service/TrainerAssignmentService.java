package com.musclelab.service;

import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.TrainerAssignmentRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class TrainerAssignmentService {

    private final TrainerAssignmentRepository repository;

    public TrainerAssignmentService(
            TrainerAssignmentRepository repository) {
        this.repository = repository;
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
        return repository.save(assignment);
    }
}