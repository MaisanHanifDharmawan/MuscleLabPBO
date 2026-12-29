package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "trainer_assignments")
public class TrainerAssignment {

    @Id
    @Column(name = "assignment_id")
    private String assignmentId;

    @Column(name = "schedule_id", nullable = false)
    private String scheduleId;

    @Column(name = "trainer_id", nullable = false)
    private String trainerId;

    protected TrainerAssignment() {
        // untuk JPA
    }

    public TrainerAssignment(String scheduleId, String trainerId) {
        this.scheduleId = scheduleId;
        this.trainerId = trainerId;
    }

    public boolean createAssignment() {
        if (isBlank(scheduleId) || isBlank(trainerId)) {
            return false;
        }

        if (assignmentId == null) {
            assignmentId = UUID.randomUUID().toString();
        }

        return true;
    }

    public boolean updateTrainer(String trainerId) {
        if (isBlank(trainerId)) {
            return false;
        }

        this.trainerId = trainerId;
        return true;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String getTrainerId() {
        return trainerId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TrainerAssignment assignment)) {
            return false;
        }
        return assignmentId != null
                && assignmentId.equals(assignment.assignmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(assignmentId);
    }
}