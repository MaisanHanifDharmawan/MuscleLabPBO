package com.musclelab.repository;

import com.musclelab.model.TrainerAssignment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainerAssignmentRepository
        extends JpaRepository<TrainerAssignment, String> {

    List<TrainerAssignment> findByScheduleId(String scheduleId);

    List<TrainerAssignment> findByTrainerId(String trainerId);
}