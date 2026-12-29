package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.ScheduleRepository;
import com.musclelab.repository.TrainerAssignmentRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrainerAssignmentServiceTest {

    private TrainerAssignmentRepository repository;
    private ScheduleRepository scheduleRepository;
    private TrainerAssignmentService service;

    private final LocalDate date = LocalDate.of(2026, 12, 28);

    @BeforeEach
    void setUp() {
        repository = mock(TrainerAssignmentRepository.class);
        scheduleRepository = mock(ScheduleRepository.class);
        service = new TrainerAssignmentService(
                repository, scheduleRepository);
    }

    private Schedule createSchedule(LocalTime start, LocalTime end) {
        Schedule schedule = new Schedule("class-1", date, start, end);
        schedule.createSchedule();
        return schedule;
    }

    @Test
    void saveValidAssignment() {
        TrainerAssignment assignment =
                new TrainerAssignment("schedule-1", "trainer-1");

        Schedule schedule = createSchedule(
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        when(scheduleRepository.findById("schedule-1"))
                .thenReturn(Optional.of(schedule));
        when(repository.findByTrainerId("trainer-1"))
                .thenReturn(List.of());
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

        when(scheduleRepository.findById("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.save(assignment));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectOverlappingTrainerSchedule() {
        TrainerAssignment assignment =
                new TrainerAssignment("schedule-2", "trainer-1");
        TrainerAssignment existing =
                new TrainerAssignment("schedule-1", "trainer-1");
        existing.createAssignment();

        Schedule oldSchedule = createSchedule(
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        Schedule newSchedule = createSchedule(
                LocalTime.of(9, 30), LocalTime.of(10, 30));

        when(scheduleRepository.findById("schedule-1"))
                .thenReturn(Optional.of(oldSchedule));
        when(scheduleRepository.findById("schedule-2"))
                .thenReturn(Optional.of(newSchedule));
        when(repository.findByTrainerId("trainer-1"))
                .thenReturn(List.of(existing));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.save(assignment));

        assertEquals(
                "Trainer sudah memiliki penugasan pada waktu yang bentrok.",
                error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void allowBackToBackTrainerSchedule() {
        TrainerAssignment assignment =
                new TrainerAssignment("schedule-2", "trainer-1");
        TrainerAssignment existing =
                new TrainerAssignment("schedule-1", "trainer-1");
        existing.createAssignment();

        Schedule oldSchedule = createSchedule(
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        Schedule newSchedule = createSchedule(
                LocalTime.of(10, 0), LocalTime.of(11, 0));

        when(scheduleRepository.findById("schedule-1"))
                .thenReturn(Optional.of(oldSchedule));
        when(scheduleRepository.findById("schedule-2"))
                .thenReturn(Optional.of(newSchedule));
        when(repository.findByTrainerId("trainer-1"))
                .thenReturn(List.of(existing));
        when(repository.save(assignment)).thenReturn(assignment);

        assertSame(assignment, service.save(assignment));
        verify(repository).save(assignment);
    }
}