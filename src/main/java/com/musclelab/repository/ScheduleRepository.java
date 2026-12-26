package com.musclelab.repository;

import com.musclelab.model.Schedule;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository
        extends JpaRepository<Schedule, String> {

    List<Schedule> findByScheduleDate(LocalDate scheduleDate);

    List<Schedule> findByClassId(String classId);
}