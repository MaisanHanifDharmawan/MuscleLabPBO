package com.musclelab.service;

import com.musclelab.model.Schedule;
import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.ScheduleRepository;
import com.musclelab.repository.TrainerAssignmentRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleService {

    private final ScheduleRepository repository;
    private final TrainerAssignmentRepository assignmentRepository;

    public ScheduleService(
            ScheduleRepository repository,
            TrainerAssignmentRepository assignmentRepository) {
        this.repository = repository;
        this.assignmentRepository = assignmentRepository;
    }

    // Menampilkan seluruh jadwal
    public List<Schedule> findAll() {
        return repository.findAll();
    }

    // Mencari jadwal berdasarkan ID
    public Optional<Schedule> findById(String scheduleId) {
        return repository.findById(scheduleId);
    }

    // Mencari jadwal berdasarkan tanggal
    public List<Schedule> findByDate(LocalDate date) {
        return repository.findByScheduleDate(date);
    }

    // Mencari jadwal berdasarkan kelas
    public List<Schedule> findByClassId(String classId) {
        return repository.findByClassId(classId);
    }

    // Menambahkan jadwal
    @Transactional
    public Schedule save(Schedule schedule) {
        validateScheduleData(
                schedule.getClassId(),
                schedule.getScheduleDate(),
                schedule.getStartTime(),
                schedule.getEndTime()
        );

        validateScheduleConflict(
                schedule.getClassId(),
                schedule.getScheduleDate(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                null
        );

        schedule.createSchedule();
        return repository.save(schedule);
    }

    // Mengubah jadwal
    @Transactional
    public Schedule update(
            String scheduleId,
            String classId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {

        if (scheduleId == null || scheduleId.isBlank()) {
            throw new IllegalArgumentException(
                    "ID jadwal tidak boleh kosong.");
        }

        Schedule schedule = repository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jadwal tidak ditemukan."));

        validateScheduleData(classId, date, startTime, endTime);

        validateScheduleConflict(
                classId,
                date,
                startTime,
                endTime,
                scheduleId
        );

        schedule.updateSchedule(
                classId,
                date,
                startTime,
                endTime
        );

        return repository.save(schedule);
    }

    // Menghapus jadwal beserta penugasan trainernya
    @Transactional
    public void delete(String scheduleId) {
        if (scheduleId == null || scheduleId.isBlank()) {
            throw new IllegalArgumentException(
                    "ID jadwal tidak boleh kosong.");
        }

        Schedule schedule = repository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jadwal tidak ditemukan."));

        List<TrainerAssignment> assignments =
                assignmentRepository.findByScheduleId(scheduleId);

        assignmentRepository.deleteAll(assignments);
        repository.delete(schedule);
    }

    // Validasi data jadwal
    private void validateScheduleData(
            String classId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {

        if (classId == null || classId.isBlank()) {
            throw new IllegalArgumentException(
                    "Kelas wajib dipilih.");
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Tanggal jadwal wajib diisi.");
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Jam mulai dan jam selesai wajib diisi.");
        }

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(
                    "Jam selesai harus lebih besar dari jam mulai.");
        }
    }

    // Memeriksa bentrok jadwal pada kelas dan tanggal yang sama
    private void validateScheduleConflict(
            String classId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String excludedScheduleId) {

        List<Schedule> schedules =
                repository.findByClassId(classId);

        boolean conflict = schedules.stream()
                .filter(schedule ->
                        schedule.getScheduleDate().equals(date))
                .filter(schedule ->
                        excludedScheduleId == null
                        || !schedule.getScheduleId()
                                .equals(excludedScheduleId))
                .anyMatch(schedule ->
                        startTime.isBefore(schedule.getEndTime())
                        && endTime.isAfter(schedule.getStartTime()));

        if (conflict) {
            throw new IllegalArgumentException(
                    "Jadwal kelas bentrok dengan jadwal lain.");
        }
    }
}