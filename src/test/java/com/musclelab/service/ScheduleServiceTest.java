package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.repository.GymClassRepository;
import com.musclelab.repository.ScheduleRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScheduleServiceTest {

    private ScheduleRepository repository;
    private GymClassRepository gymClassRepository;
    private ScheduleService service;

    @BeforeEach
    void setUp() {
        repository = mock(ScheduleRepository.class);
        gymClassRepository = mock(GymClassRepository.class);
        service = new ScheduleService(repository, gymClassRepository);
    }

    @Test
    void saveValidSchedule() {
        Schedule schedule = new Schedule(
                "class-1",
                LocalDate.of(2026, 12, 28),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        when(gymClassRepository.existsById("class-1")).thenReturn(true);
        when(repository.save(schedule)).thenReturn(schedule);

        Schedule result = service.save(schedule);

        assertNotNull(result.getScheduleId());
        verify(repository).save(schedule);
    }

    @Test
    void rejectUnknownClass() {
        Schedule schedule = new Schedule(
                "unknown",
                LocalDate.of(2026, 12, 28),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(schedule));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectInvalidTime() {
        Schedule schedule = new Schedule(
                "class-1",
                LocalDate.of(2026, 12, 28),
                LocalTime.of(10, 0),
                LocalTime.of(9, 0));

        when(gymClassRepository.existsById("class-1")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(schedule));
        verify(repository, never()).save(any());
    }
}