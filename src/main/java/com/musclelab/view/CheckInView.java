package com.musclelab.view;

import com.musclelab.controller.CheckInController;
import com.musclelab.controller.CheckInResult;
import com.musclelab.model.CheckInRecord;
import com.musclelab.model.port.CurrentUserProvider;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route("check-in")
@PageTitle("Check-in - MuscleLab")
@RolesAllowed("MEMBER")
public class CheckInView extends VerticalLayout {

    private final CheckInController controller;
    private final CurrentUserProvider currentUser;
    private final Grid<CheckInRecord> grid = new Grid<>(CheckInRecord.class, false);

    public CheckInView(CheckInController controller, CurrentUserProvider currentUser) {
        this.controller = controller;
        this.currentUser = currentUser;

        grid.addColumn(CheckInRecord::getCheckInDate).setHeader("Tanggal");
        grid.addColumn(CheckInRecord::getCheckInTime).setHeader("Jam");
        grid.addColumn(r -> r.isVerificationStatus() ? "Terverifikasi" : "Ditolak").setHeader("Status");

        add(new H2("Check-in Gym"),
                new Button("Check-in sekarang", e -> checkIn()),
                grid);
        refresh();
    }

    private void checkIn() {
        String memberId = currentUser.userId().orElse(null);
        if (memberId == null) {
            Notification.show("Anda belum login");
            return;
        }
        CheckInResult hasil = controller.checkIn(memberId);
        Notification.show(hasil.message(), 4000, Notification.Position.MIDDLE);
        refresh();
    }

    private void refresh() {
        currentUser.userId().ifPresent(id -> grid.setItems(controller.riwayat(id)));
    }
}
