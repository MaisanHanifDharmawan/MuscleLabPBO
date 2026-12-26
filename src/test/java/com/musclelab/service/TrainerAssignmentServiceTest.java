package com.musclelab.service;

import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.ScheduleRepository;
import com.musclelab.repository.TrainerAssignmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrainerAssignmentServiceTest {

    private TrainerAssignmentRepository repository;
    private ScheduleRepository scheduleRepository;
    private TrainerAssignmentService service;

    @BeforeEach
    void setUp() {
        repository = mock(TrainerAssignmentRepository.class);
        scheduleRepository = mock(ScheduleRepository.class);
        service = new TrainerAssignmentService(
                repository, scheduleRepository);
    }

    @Test
    void saveValidAssignment() {
        TrainerAssignment assignment =
                new TrainerAssignment("schedule-1", "trainer-1");

        when(scheduleRepository.existsById("schedule-1"))
                .thenReturn(true);
        when(repository.save(assignment)).thenReturn(assignment);

        TrainerAssignment result = service.save(assignment);

        assertNotNull(result.getAssignmentId());
        verify(repository).save(assignment);
    }

    @Test
    void rejectNullAssignment() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectBlankTrainerId() {
        TrainerAssignment assignment =
                new TrainerAssignment("schedule-1", " ");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(assignment));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectUnknownSchedule() {
        TrainerAssignment assignment =
                new TrainerAssignment("unknown", "trainer-1");

        when(scheduleRepository.existsById("unknown"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(assignment));

        verify(repository, never()).save(any());
    }
}