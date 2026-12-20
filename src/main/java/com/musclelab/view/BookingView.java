package com.musclelab.view;

import com.musclelab.controller.BookingController;
import com.musclelab.model.Booking;
import com.musclelab.model.BookingStatus;
import com.musclelab.model.port.TimeSlot;
import com.musclelab.model.port.TrainerInfo;
import com.musclelab.service.BookingResult;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Halaman booking + riwayat member (T5.1/T5.2, acuan Lampiran Gambar 5).
 * Hanya peran MEMBER (T6.2); semua penolakan validasi ditampilkan sebagai
 * pesan yang jelas dalam Bahasa Indonesia (T6.3), tanpa stack trace.
 */
@Route("booking")
@PageTitle("Booking - MuscleLab")
@RolesAllowed("MEMBER")
public class BookingView extends VerticalLayout {

    private final BookingController bookingController;

    private final ComboBox<TrainerInfo> trainerCombo = new ComboBox<>("Personal Trainer");
    private final DatePicker datePicker = new DatePicker("Tanggal sesi");
    private final ComboBox<String> timeCombo = new ComboBox<>("Jam sesi");
    private final TextArea notesArea = new TextArea("Catatan (opsional)");
    private final VerticalLayout alternativesLayout = new VerticalLayout();
    private final Grid<Booking> historyGrid = new Grid<>(Booking.class, false);

    public BookingView(BookingController bookingController) {
        this.bookingController = bookingController;

        trainerCombo.setItems(bookingController.chooseTrainer());
        trainerCombo.setItemLabelGenerator(t -> t.name() + " - " + t.specialization());
        trainerCombo.setWidth("320px");

        datePicker.setMin(LocalDate.now());
        datePicker.setValue(LocalDate.now().plusDays(1));
        datePicker.setWidth("200px");

        timeCombo.setItems(IntStream.rangeClosed(7, 20)
                .mapToObj(hour -> String.format("%02d:00", hour)).toList());
        timeCombo.setWidth("140px");

        notesArea.setWidth("420px");
        alternativesLayout.setSpacing(false);
        alternativesLayout.setPadding(false);

        Button bookButton = new Button("Buat Booking", event -> submitBooking());
        Button logoutButton = new Button("Logout", event -> ViewSupport.logout());

        HorizontalLayout formRow = new HorizontalLayout(trainerCombo, datePicker, timeCombo);
        formRow.setAlignItems(Alignment.END);

        configureHistoryGrid();

        add(new H2("Booking Personal Trainer"), formRow, notesArea,
                new HorizontalLayout(bookButton), alternativesLayout,
                new H2("Riwayat Booking Saya"), historyGrid,
                new HorizontalLayout(logoutButton));
        refreshHistory();
    }

    private void submitBooking() {
        alternativesLayout.removeAll();
        try {
            TrainerInfo trainer = trainerCombo.getValue();
            BookingResult result = bookingController.bookPersonalTrainer(
                    ViewSupport.currentUsername(),
                    trainer == null ? null : trainer.trainerId(),
                    datePicker.getValue(),
                    timeCombo.getValue(),
                    notesArea.getValue());

            if (result.success()) {
                notify(result.message(), true);
                refreshHistory();
            } else {
                notify(result.message(), false);
                showAlternatives(result.alternativeSlots());
            }
        } catch (RuntimeException ex) {
            notify("Terjadi kesalahan saat membuat booking. Silakan coba lagi.", false);
        }
    }

    private void showAlternatives(List<TimeSlot> alternatives) {
        if (alternatives.isEmpty()) {
            return;
        }
        alternativesLayout.add(new Paragraph("Slot alternatif yang tersedia:"));
        for (TimeSlot slot : alternatives) {
            Button slotButton = new Button("Pakai slot " + slot.format(), event -> {
                datePicker.setValue(slot.date());
                timeCombo.setValue(slot.time());
                alternativesLayout.removeAll();
            });
            alternativesLayout.add(slotButton);
        }
    }

    private void configureHistoryGrid() {
        historyGrid.addColumn(Booking::getSessionDate).setHeader("Tanggal").setAutoWidth(true);
        historyGrid.addColumn(Booking::getSessionTime).setHeader("Jam").setAutoWidth(true);
        historyGrid.addColumn(Booking::getTrainerId).setHeader("Trainer").setAutoWidth(true);
        historyGrid.addColumn(Booking::getStatus).setHeader("Status").setAutoWidth(true);
        historyGrid.addColumn(Booking::getNotes).setHeader("Catatan").setAutoWidth(true);
        historyGrid.addComponentColumn(booking -> {
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                return new Span("-");
            }
            Button cancelButton = new Button("Batalkan", event -> cancelBooking(booking));
            return cancelButton;
        }).setHeader("Aksi").setAutoWidth(true);
    }

    private void cancelBooking(Booking booking) {
        try {
            BookingResult result = bookingController.cancelBooking(
                    booking.getBookingId(), ViewSupport.currentUsername());
            notify(result.message(), result.success());
            refreshHistory();
        } catch (RuntimeException ex) {
            notify("Terjadi kesalahan saat membatalkan booking. Silakan coba lagi.", false);
        }
    }

    private void refreshHistory() {
        String memberId = ViewSupport.currentUsername();
        historyGrid.setItems(memberId == null ? List.of() : bookingController.viewBookingHistory(memberId));
    }

    private void notify(String message, boolean success) {
        Notification notification = new Notification(message, 6000);
        notification.addThemeVariants(
                success ? NotificationVariant.LUMO_SUCCESS : NotificationVariant.LUMO_ERROR);
        notification.open();
    }
}
