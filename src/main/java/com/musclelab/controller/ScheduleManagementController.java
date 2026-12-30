
package com.musclelab.controller;

import com.musclelab.model.GymClass;
import com.musclelab.model.PersonalTrainer;
import com.musclelab.model.Schedule;
import com.musclelab.model.TrainerAssignment;
import com.musclelab.repository.PersonalTrainerRepository;
import com.musclelab.service.GymClassService;
import com.musclelab.service.ScheduleService;
import com.musclelab.service.TrainerAssignmentService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class ScheduleManagementController {

    private final ScheduleService scheduleService;
    private final TrainerAssignmentService assignmentService;
    private final GymClassService gymClassService;
    private final PersonalTrainerRepository trainerRepository;

    public ScheduleManagementController(
            ScheduleService scheduleService,
            TrainerAssignmentService assignmentService,
            GymClassService gymClassService,
            PersonalTrainerRepository trainerRepository) {

        this.scheduleService = scheduleService;
        this.assignmentService = assignmentService;
        this.gymClassService = gymClassService;
        this.trainerRepository = trainerRepository;
    }

    // 1. Menampilkan seluruh jadwal
    public List<Schedule> viewSchedule() {
        return scheduleService.findAll();
    }

    // 2. Menampilkan seluruh kelas
    public List<GymClass> listClasses() {
        return gymClassService.findAll();
    }

    // 3. Menampilkan seluruh trainer
    public List<PersonalTrainer> listTrainers() {
        return trainerRepository.findAll();
    }

    // 4. Menambah atau mengubah jadwal
    public Schedule manageSchedule(
            String action,
            String scheduleId,
            String classId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {

        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException(
                    "Aksi jadwal tidak boleh kosong.");
        }

        if ("TAMBAH".equalsIgnoreCase(action)) {

            Schedule schedule = new Schedule(
                    classId,
                    date,
                    startTime,
                    endTime
            );

            return scheduleService.save(schedule);

        } else if ("UBAH".equalsIgnoreCase(action)) {

            if (scheduleId == null || scheduleId.isBlank()) {
                throw new IllegalArgumentException(
                        "Pilih jadwal yang ingin diubah.");
            }

            return scheduleService.update(
                    scheduleId,
                    classId,
                    date,
                    startTime,
                    endTime
            );
        }

        throw new IllegalArgumentException(
                "Aksi jadwal tidak dikenal.");
    }

    // 5. Menghapus jadwal
    public void deleteSchedule(String scheduleId) {
        scheduleService.delete(scheduleId);
    }

    // 6. Menugaskan trainer ke jadwal
    public TrainerAssignment assignTrainer(
            String trainerId,
            String scheduleId) {

        if (trainerId == null || trainerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Trainer wajib dipilih.");
        }

        if (scheduleId == null || scheduleId.isBlank()) {
            throw new IllegalArgumentException(
                    "Jadwal wajib dipilih.");
        }

        boolean trainerExists = trainerRepository.findAll()
                .stream()
                .anyMatch(trainer ->
                        trainer.getTrainerId().equals(trainerId));

        if (!trainerExists) {
            throw new IllegalArgumentException(
                    "Trainer tidak ditemukan.");
        }

        scheduleService.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jadwal tidak ditemukan."));

        TrainerAssignment assignment =
                new TrainerAssignment(scheduleId, trainerId);

        return assignmentService.save(assignment);
    }

    // 7. Mengganti trainer pada jadwal
    public TrainerAssignment updateTrainerAssignment(
            String assignmentId,
            String trainerId) {

        if (assignmentId == null || assignmentId.isBlank()) {
            throw new IllegalArgumentException(
                    "ID penugasan tidak boleh kosong.");
        }

        if (trainerId == null || trainerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Trainer wajib dipilih.");
        }

        boolean trainerExists = trainerRepository.findAll()
                .stream()
                .anyMatch(trainer ->
                        trainer.getTrainerId().equals(trainerId));

        if (!trainerExists) {
            throw new IllegalArgumentException(
                    "Trainer tidak ditemukan.");
        }

        TrainerAssignment assignment = assignmentService
                .findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Penugasan trainer tidak ditemukan."));

        assignment.updateTrainer(trainerId);

        return assignmentService.save(assignment);
    }

    // 8. Menampilkan penugasan berdasarkan jadwal
    public List<TrainerAssignment> findAssignmentsBySchedule(
            String scheduleId) {

        return assignmentService.findByScheduleId(scheduleId);
    }
}
