package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.GymClassRepository;
import com.musclelab.repository.ScheduleRepository;
import com.musclelab.repository.TrainerAssignmentRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScheduleServiceTest {

    private ScheduleRepository repository;
    private GymClassRepository gymClassRepository;
    private TrainerAssignmentRepository assignmentRepository;
    private ScheduleService service;

    private final LocalDate date = LocalDate.of(2026, 12, 28);

    @BeforeEach
    void setUp() {
        repository = mock(ScheduleRepository.class);
        gymClassRepository = mock(GymClassRepository.class);
        assignmentRepository =
                mock(TrainerAssignmentRepository.class);

        service = new ScheduleService(
                repository, gymClassRepository, assignmentRepository);
    }

    @Test
    void saveValidSchedule() {
        Schedule schedule = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.save(schedule)).thenReturn(schedule);

        Schedule result = service.save(schedule);

        assertNotNull(result.getScheduleId());
        verify(repository).save(schedule);
    }

    @Test
    void rejectUnknownClass() {
        Schedule schedule = new Schedule(
                "unknown", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(schedule));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectInvalidTime() {
        Schedule schedule = new Schedule(
                "class-1", date,
                LocalTime.of(10, 0), LocalTime.of(9, 0));

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(schedule));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectOverlappingSchedule() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        Schedule newSchedule = new Schedule(
                "class-1", date,
                LocalTime.of(9, 30), LocalTime.of(10, 30));

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(existing));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(newSchedule));

        verify(repository, never()).save(any());
    }

    @Test
    void allowBackToBackSchedule() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        Schedule newSchedule = new Schedule(
                "class-1", date,
                LocalTime.of(10, 0), LocalTime.of(11, 0));

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(existing));
        when(repository.save(newSchedule)).thenReturn(newSchedule);

        assertDoesNotThrow(() -> service.save(newSchedule));
        verify(repository).save(newSchedule);
    }

    @Test
    void allowSameTimeOnDifferentDate() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        Schedule newSchedule = new Schedule(
                "class-1", date.plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(existing));
        when(repository.save(newSchedule)).thenReturn(newSchedule);

        assertDoesNotThrow(() -> service.save(newSchedule));
        verify(repository).save(newSchedule);
    }

    @Test
    void allowSavingSameSchedule() {
        Schedule schedule = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        schedule.createSchedule();

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(schedule));
        when(repository.save(schedule)).thenReturn(schedule);

        assertDoesNotThrow(() -> service.save(schedule));
        verify(repository).save(schedule);
    }

    @Test
    void rejectMissingDate() {
        Schedule schedule = new Schedule(
                "class-1", null,
                LocalTime.of(9, 0), LocalTime.of(10, 0));

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(schedule));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectTrainerScheduleConflict() {
        Schedule schedule = new Schedule(
                "class-1", date,
                LocalTime.of(10, 30), LocalTime.of(11, 30));
        schedule.createSchedule();

        Schedule otherSchedule = new Schedule(
                "class-2", date,
                LocalTime.of(11, 0), LocalTime.of(12, 0));
        otherSchedule.createSchedule();

        TrainerAssignment assigned = mock(TrainerAssignment.class);
        TrainerAssignment other = mock(TrainerAssignment.class);

        when(assigned.getTrainerId()).thenReturn("trainer-1");
        when(other.getScheduleId())
                .thenReturn(otherSchedule.getScheduleId());

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(assignmentRepository.findByScheduleId(
                schedule.getScheduleId()))
                .thenReturn(List.of(assigned));
        when(assignmentRepository.findByTrainerId("trainer-1"))
                .thenReturn(List.of(assigned, other));
        when(repository.findById(otherSchedule.getScheduleId()))
                .thenReturn(Optional.of(otherSchedule));

        when(assigned.getScheduleId())
                .thenReturn(schedule.getScheduleId());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.save(schedule));

        assertEquals("Jadwal trainer bentrok dengan jadwal lain",
                error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void allowBackToBackTrainerSchedule() {
        Schedule schedule = new Schedule(
                "class-1", date,
                LocalTime.of(10, 0), LocalTime.of(11, 0));
        schedule.createSchedule();

        Schedule otherSchedule = new Schedule(
                "class-2", date,
                LocalTime.of(11, 0), LocalTime.of(12, 0));
        otherSchedule.createSchedule();

        TrainerAssignment assigned = mock(TrainerAssignment.class);
        TrainerAssignment other = mock(TrainerAssignment.class);

        when(assigned.getTrainerId()).thenReturn("trainer-1");
        when(assigned.getScheduleId())
                .thenReturn(schedule.getScheduleId());
        when(other.getScheduleId())
                .thenReturn(otherSchedule.getScheduleId());

        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(assignmentRepository.findByScheduleId(
                schedule.getScheduleId()))
                .thenReturn(List.of(assigned));
        when(assignmentRepository.findByTrainerId("trainer-1"))
                .thenReturn(List.of(assigned, other));
        when(repository.findById(otherSchedule.getScheduleId()))
                .thenReturn(Optional.of(otherSchedule));
        when(repository.save(schedule)).thenReturn(schedule);

        assertDoesNotThrow(() -> service.save(schedule));
        verify(repository).save(schedule);
    }

    // ==========================
    // TEST BARU: UPDATE SCHEDULE
    // ==========================

    @Test
    void updateValidSchedule() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        String originalId = existing.getScheduleId();

        when(repository.findById(originalId))
                .thenReturn(Optional.of(existing));
        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Schedule result = service.update(
                originalId, "class-1", date.plusDays(1),
                LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertEquals(originalId, result.getScheduleId());
        assertEquals("class-1", result.getClassId());
        assertEquals(date.plusDays(1), result.getScheduleDate());
        assertEquals(LocalTime.of(10, 0), result.getStartTime());
        assertEquals(LocalTime.of(11, 0), result.getEndTime());
        verify(repository).save(existing);
        verify(assignmentRepository).findByScheduleId(originalId);
    }

    @Test
    void allowUpdateWithoutConflictWithItself() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        String id = existing.getScheduleId();

        when(repository.findById(id))
                .thenReturn(Optional.of(existing));
        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Schedule result = service.update(
                id, "class-1", date,
                LocalTime.of(9, 30), LocalTime.of(10, 30));

        assertEquals(id, result.getScheduleId());
        assertEquals(LocalTime.of(9, 30), result.getStartTime());
        assertEquals(LocalTime.of(10, 30), result.getEndTime());
        verify(repository).save(existing);
    }

    @Test
    void rejectUpdateWithClassConflict() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        Schedule other = new Schedule(
                "class-1", date,
                LocalTime.of(11, 0), LocalTime.of(12, 0));
        other.createSchedule();

        String id = existing.getScheduleId();

        when(repository.findById(id))
                .thenReturn(Optional.of(existing));
        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(existing, other));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(
                        id, "class-1", date,
                        LocalTime.of(10, 30), LocalTime.of(11, 30)));

        assertEquals("Jadwal kelas bentrok dengan jadwal lain",
                error.getMessage());
        assertEquals("class-1", existing.getClassId());
        assertEquals(date, existing.getScheduleDate());
        assertEquals(LocalTime.of(9, 0), existing.getStartTime());
        assertEquals(LocalTime.of(10, 0), existing.getEndTime());
        verify(repository, never()).save(any());
    }

    @Test
    void rejectUpdateWithTrainerConflict() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        Schedule other = new Schedule(
                "class-2", date,
                LocalTime.of(11, 0), LocalTime.of(12, 0));
        other.createSchedule();

        String id = existing.getScheduleId();

        TrainerAssignment assigned = mock(TrainerAssignment.class);
        TrainerAssignment otherAssignment =
                mock(TrainerAssignment.class);

        when(assigned.getTrainerId()).thenReturn("trainer-1");
        when(assigned.getScheduleId()).thenReturn(id);
        when(otherAssignment.getScheduleId())
                .thenReturn(other.getScheduleId());

        when(repository.findById(id))
                .thenReturn(Optional.of(existing));
        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);
        when(repository.findByClassId("class-1"))
                .thenReturn(List.of(existing));
        when(assignmentRepository.findByScheduleId(id))
                .thenReturn(List.of(assigned));
        when(assignmentRepository.findByTrainerId("trainer-1"))
                .thenReturn(List.of(assigned, otherAssignment));
        when(repository.findById(other.getScheduleId()))
                .thenReturn(Optional.of(other));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(
                        id, "class-1", date,
                        LocalTime.of(10, 30), LocalTime.of(11, 30)));

        assertEquals("Jadwal trainer bentrok dengan jadwal lain",
                error.getMessage());
        assertEquals("class-1", existing.getClassId());
        assertEquals(date, existing.getScheduleDate());
        assertEquals(LocalTime.of(9, 0), existing.getStartTime());
        assertEquals(LocalTime.of(10, 0), existing.getEndTime());
        verify(repository, never()).save(any());
    }

    @Test
    void rejectUpdateUnknownSchedule() {
        when(repository.findById("missing-id"))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(
                        "missing-id", "class-1", date,
                        LocalTime.of(9, 0), LocalTime.of(10, 0)));

        assertEquals("Schedule tidak ditemukan", error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void rejectUpdateInvalidTime() {
        Schedule existing = new Schedule(
                "class-1", date,
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        existing.createSchedule();

        String id = existing.getScheduleId();

        when(repository.findById(id))
                .thenReturn(Optional.of(existing));
        when(gymClassRepository.existsById("class-1"))
                .thenReturn(true);

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(
                        id, "class-1", date,
                        LocalTime.of(11, 0), LocalTime.of(10, 0)));

        assertEquals("Jam mulai harus sebelum jam selesai",
                error.getMessage());
        assertEquals(LocalTime.of(9, 0), existing.getStartTime());
        assertEquals(LocalTime.of(10, 0), existing.getEndTime());
        verify(repository, never()).save(any());
    }
}