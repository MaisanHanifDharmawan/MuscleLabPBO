package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "schedules")
public class Schedule {

    @Id
    @Column(name = "schedule_id")
    private String scheduleId;

    @Column(name = "class_id", nullable = false)
    private String classId;

    @Column(name = "schedule_date", nullable = false)
    private LocalDate scheduleDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    protected Schedule() {
        // untuk JPA
    }

    public Schedule(String classId, LocalDate scheduleDate,
                    LocalTime startTime, LocalTime endTime) {
        this.classId = classId;
        this.scheduleDate = scheduleDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public boolean createSchedule() {
        if (!isValid(classId, scheduleDate, startTime, endTime)) {
            return false;
        }

        if (scheduleId == null) {
            scheduleId = UUID.randomUUID().toString();
        }

        return true;
    }

    public boolean updateSchedule(String classId,
                                  LocalDate scheduleDate,
                                  LocalTime startTime,
                                  LocalTime endTime) {
        if (!isValid(classId, scheduleDate, startTime, endTime)) {
            return false;
        }

        this.classId = classId;
        this.scheduleDate = scheduleDate;
        this.startTime = startTime;
        this.endTime = endTime;
        return true;
    }

    private static boolean isValid(String classId,
                                   LocalDate date,
                                   LocalTime start,
                                   LocalTime end) {
        return classId != null && !classId.isBlank()
                && date != null
                && start != null
                && end != null
                && end.isAfter(start);
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String getClassId() {
        return classId;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Schedule schedule)) {
            return false;
        }
        return scheduleId != null
                && scheduleId.equals(schedule.scheduleId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(scheduleId);
    }
}