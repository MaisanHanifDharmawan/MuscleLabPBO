package com.musclelab.view;

import com.musclelab.controller.TrainingController;
import com.musclelab.model.Booking;
import com.musclelab.model.BookingStatus;
import com.musclelab.service.BookingResult;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import java.util.List;

/**
 * Jadwal sesi trainer + tombol Confirm (T5.3, acuan Gambar 12).
 * Hanya peran TRAINER (T6.2); tombol hanya muncul pada booking PENDING
 * milik trainer yang sedang login, dan kepemilikan dicek ulang di server.
 */
@Route("training")
@PageTitle("Jadwal Training - MuscleLab")
@RolesAllowed("TRAINER")
public class TrainingScheduleView extends VerticalLayout {

    private final TrainingController trainingController;
    private final Grid<Booking> scheduleGrid = new Grid<>(Booking.class, false);

    public TrainingScheduleView(TrainingController trainingController) {
        this.trainingController = trainingController;

        scheduleGrid.addColumn(Booking::getSessionDate).setHeader("Tanggal").setAutoWidth(true);
        scheduleGrid.addColumn(Booking::getSessionTime).setHeader("Jam").setAutoWidth(true);
        scheduleGrid.addColumn(Booking::getMemberId).setHeader("Member").setAutoWidth(true);
        scheduleGrid.addColumn(Booking::getStatus).setHeader("Status").setAutoWidth(true);
        scheduleGrid.addColumn(Booking::getNotes).setHeader("Catatan").setAutoWidth(true);
        scheduleGrid.addComponentColumn(booking -> {
            if (booking.getStatus() != BookingStatus.PENDING) {
                return new Span("-");
            }
            Button confirmButton = new Button("Confirm", event -> confirmBooking(booking));
            return confirmButton;
        }).setHeader("Aksi").setAutoWidth(true);

        add(new H2("Jadwal Sesi Training"),
                new Paragraph("Sesi PENDING milik Anda dapat dikonfirmasi dengan tombol Confirm."),
                scheduleGrid,
                new HorizontalLayout(new Button("Logout", event -> ViewSupport.logout())));
        refreshSchedule();
    }

    private void confirmBooking(Booking booking) {
        try {
            BookingResult result = trainingController.confirmTrainingSession(
                    booking.getBookingId(), ViewSupport.currentUsername());
            notify(result.message(), result.success());
            refreshSchedule();
        } catch (RuntimeException ex) {
            notify("Terjadi kesalahan saat mengonfirmasi sesi. Silakan coba lagi.", false);
        }
    }

    private void notify(String message, boolean success) {
        Notification notification = new Notification(message, 6000);
        notification.addThemeVariants(
                success ? NotificationVariant.LUMO_SUCCESS : NotificationVariant.LUMO_ERROR);
        notification.open();
    }

    private void refreshSchedule() {
        String trainerId = ViewSupport.currentUsername();
        scheduleGrid.setItems(trainerId == null ? List.of() : trainingController.viewTrainingSchedule(trainerId));
    }
}
