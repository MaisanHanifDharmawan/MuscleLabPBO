
package com.musclelab.view;

import com.musclelab.controller.ScheduleManagementController;
import com.musclelab.model.GymClass;
import com.musclelab.model.PersonalTrainer;
import com.musclelab.model.Schedule;
import com.musclelab.model.TrainerAssignment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Route("admin/schedules")
@PageTitle("Kelola Jadwal - MuscleLab")
@RolesAllowed("ADMIN")
public class ScheduleManagementView extends VerticalLayout {

    private final ScheduleManagementController controller;

    private final Grid<Schedule> scheduleGrid = new Grid<>(Schedule.class, false);
    private final Grid<TrainerAssignment> assignmentGrid =
            new Grid<>(TrainerAssignment.class, false);

    private final ComboBox<GymClass> classField =
            new ComboBox<>("Kelas");

    private final DatePicker dateField =
            new DatePicker("Tanggal");

    private final TimePicker startTimeField =
            new TimePicker("Jam Mulai");

    private final TimePicker endTimeField =
            new TimePicker("Jam Selesai");

    private final ComboBox<PersonalTrainer> trainerField =
            new ComboBox<>("Pilih Trainer");

    private final Paragraph selectedScheduleLabel =
            new Paragraph("Belum ada jadwal dipilih.");

    private List<GymClass> classes;
    private List<PersonalTrainer> trainers;

    private Schedule selectedSchedule;
    private TrainerAssignment selectedAssignment;

    public ScheduleManagementView(
            ScheduleManagementController controller) {

        this.controller = controller;

        setSizeFull();
        setPadding(true);

        loadReferenceData();
        configureScheduleGrid();
        configureAssignmentGrid();

        Button addButton = new Button(
                "Tambah Jadwal",
                event -> manageSchedule("TAMBAH"));

        Button updateButton = new Button(
                "Ubah Jadwal",
                event -> manageSchedule("UBAH"));

        Button clearButton = new Button(
                "Bersihkan Form",
                event -> clearForm());

        Button assignButton = new Button(
                "Simpan Penugasan",
                event -> saveAssignment());

        Button logoutButton = new Button(
                "Logout",
                event -> ViewSupport.logout());

        classField.setWidth("250px");
        dateField.setWidth("180px");
        startTimeField.setWidth("150px");
        endTimeField.setWidth("150px");
        trainerField.setWidth("300px");

        HorizontalLayout scheduleForm = new HorizontalLayout(
                classField,
                dateField,
                startTimeField,
                endTimeField);

        HorizontalLayout scheduleActions = new HorizontalLayout(
                addButton,
                updateButton,
                clearButton);

        HorizontalLayout assignmentForm = new HorizontalLayout(
                trainerField,
                assignButton);

        add(
                new H2("Kelola Jadwal Kelas"),
                new Paragraph(
                        "Tambah, ubah, dan lihat jadwal kelas MuscleLab."),
                scheduleGrid,
                new H2("Form Jadwal"),
                scheduleForm,
                scheduleActions,
                new H2("Penugasan Trainer"),
                selectedScheduleLabel,
                assignmentGrid,
                assignmentForm,
                new HorizontalLayout(logoutButton)
        );

        refreshSchedules();
    }

    private void loadReferenceData() {
        classes = controller.listClasses();
        trainers = controller.listTrainers();

        classField.setItems(classes);
        classField.setItemLabelGenerator(
                GymClass::getClassName);
        classField.setPlaceholder("Pilih kelas");

        trainerField.setItems(trainers);
        trainerField.setItemLabelGenerator(
                trainer -> trainer.getNamaTrainer()
                        + " (" + trainer.getTrainerId() + ")");
        trainerField.setPlaceholder("Pilih trainer");
    }

    private void configureScheduleGrid() {
        scheduleGrid.addColumn(Schedule::getScheduleId)
                .setHeader("ID Jadwal")
                .setAutoWidth(true);

        scheduleGrid.addColumn(
                schedule -> getClassName(schedule.getClassId()))
                .setHeader("Nama Kelas")
                .setAutoWidth(true);

        scheduleGrid.addColumn(Schedule::getScheduleDate)
                .setHeader("Tanggal")
                .setAutoWidth(true);

        scheduleGrid.addColumn(Schedule::getStartTime)
                .setHeader("Jam Mulai")
                .setAutoWidth(true);

        scheduleGrid.addColumn(Schedule::getEndTime)
                .setHeader("Jam Selesai")
                .setAutoWidth(true);

        scheduleGrid.setSizeFull();

        scheduleGrid.asSingleSelect()
                .addValueChangeListener(event -> {
                    Schedule selected = event.getValue();

                    if (selected != null) {
                        selectSchedule(selected);
                    }
                });
    }

    private void configureAssignmentGrid() {
        assignmentGrid.addColumn(
                TrainerAssignment::getAssignmentId)
                .setHeader("ID Penugasan")
                .setAutoWidth(true);

        assignmentGrid.addColumn(
                assignment -> getTrainerName(
                        assignment.getTrainerId()))
                .setHeader("Nama Trainer")
                .setAutoWidth(true);

        assignmentGrid.addColumn(
                TrainerAssignment::getTrainerId)
                .setHeader("ID Trainer")
                .setAutoWidth(true);

        assignmentGrid.setSizeFull();

        assignmentGrid.asSingleSelect()
                .addValueChangeListener(event -> {
                    selectedAssignment = event.getValue();

                    if (selectedAssignment != null) {
                        PersonalTrainer trainer =
                                findTrainer(
                                        selectedAssignment.getTrainerId());

                        trainerField.setValue(trainer);
                    }
                });
    }

    private void selectSchedule(Schedule schedule) {
        selectedSchedule = schedule;
        selectedAssignment = null;

        GymClass gymClass = findClass(schedule.getClassId());

        classField.setValue(gymClass);
        dateField.setValue(schedule.getScheduleDate());
        startTimeField.setValue(schedule.getStartTime());
        endTimeField.setValue(schedule.getEndTime());

        selectedScheduleLabel.setText(
                "Jadwal terpilih: " + getClassName(schedule.getClassId())
                + " | " + schedule.getScheduleDate());

        trainerField.clear();

        refreshAssignments();
    }

    private void manageSchedule(String action) {
        try {
            String scheduleId = selectedSchedule == null
                    ? null
                    : selectedSchedule.getScheduleId();

            if (classField.isEmpty()
                    || dateField.isEmpty()
                    || startTimeField.isEmpty()
                    || endTimeField.isEmpty()) {

                throw new IllegalArgumentException(
                        "Semua data jadwal wajib diisi.");
            }

            Schedule saved = controller.manageSchedule(
                    action,
                    scheduleId,
                    classField.getValue().getClassId(),
                    dateField.getValue(),
                    startTimeField.getValue(),
                    endTimeField.getValue());

            notify(
                    "Jadwal berhasil disimpan: "
                    + saved.getScheduleId(),
                    true);

            clearForm();
            refreshSchedules();

        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
    }

    private void saveAssignment() {
        try {
            if (selectedSchedule == null) {
                throw new IllegalArgumentException(
                        "Pilih jadwal terlebih dahulu.");
            }

            if (trainerField.isEmpty()) {
                throw new IllegalArgumentException(
                        "Pilih trainer terlebih dahulu.");
            }

            TrainerAssignment saved;

            if (selectedAssignment == null) {
                saved = controller.assignTrainer(
                        trainerField.getValue().getTrainerId(),
                        selectedSchedule.getScheduleId());
            } else {
                saved = controller.updateTrainerAssignment(
                        selectedAssignment.getAssignmentId(),
                        trainerField.getValue().getTrainerId());
            }

            notify(
                    "Penugasan trainer berhasil disimpan: "
                    + saved.getTrainerId(),
                    true);

            selectedAssignment = null;
            trainerField.clear();

            refreshAssignments();

        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
    }

    private void refreshSchedules() {
        try {
            scheduleGrid.setItems(controller.viewSchedule());
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
    }

    private void refreshAssignments() {
        if (selectedSchedule == null) {
            assignmentGrid.setItems(List.of());
            return;
        }

        try {
            assignmentGrid.setItems(
                    controller.findAssignmentsBySchedule(
                            selectedSchedule.getScheduleId()));
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
    }

    private void clearForm() {
        selectedSchedule = null;
        selectedAssignment = null;

        scheduleGrid.deselectAll();
        assignmentGrid.deselectAll();

        classField.clear();
        dateField.clear();
        startTimeField.clear();
        endTimeField.clear();
        trainerField.clear();

        selectedScheduleLabel.setText(
                "Belum ada jadwal dipilih.");

        assignmentGrid.setItems(List.of());
    }

    private GymClass findClass(String classId) {
        return classes.stream()
                .filter(gymClass ->
                        gymClass.getClassId().equals(classId))
                .findFirst()
                .orElse(null);
    }

    private PersonalTrainer findTrainer(String trainerId) {
        return trainers.stream()
                .filter(trainer ->
                        trainer.getTrainerId().equals(trainerId))
                .findFirst()
                .orElse(null);
    }

    private String getClassName(String classId) {
        GymClass gymClass = findClass(classId);

        return gymClass == null
                ? "Kelas tidak ditemukan"
                : gymClass.getClassName();
    }

    private String getTrainerName(String trainerId) {
        PersonalTrainer trainer = findTrainer(trainerId);

        return trainer == null
                ? "Trainer tidak ditemukan"
                : trainer.getNamaTrainer();
    }

    private String errorMessage(RuntimeException ex) {
        return ex.getMessage() != null
                && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "Terjadi kesalahan. Silakan coba lagi.";
    }

    private void notify(String message, boolean success) {
        Notification notification =
                new Notification(message, 6000);

        notification.addThemeVariants(
                success
                ? NotificationVariant.LUMO_SUCCESS
                : NotificationVariant.LUMO_ERROR);

        notification.open();
    }
}
