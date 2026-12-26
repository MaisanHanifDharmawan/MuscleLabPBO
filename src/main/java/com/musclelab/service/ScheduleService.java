package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.repository.ScheduleRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private final ScheduleRepository repository;

    public ScheduleService(ScheduleRepository repository) {
        this.repository = repository;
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
        return repository.save(schedule);
    }
}