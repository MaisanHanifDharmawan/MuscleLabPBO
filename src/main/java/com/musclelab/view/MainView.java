package com.musclelab.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/**
 * Halaman utama setelah login: menu ke modul Anggota 3.
 * Akses per view diatur oleh peran di masing-masing view (T6.2):
 * MEMBER membuka Booking/Chatbot, TRAINER membuka Jadwal Training.
 */
@Route("")
@PageTitle("MuscleLab")
public class MainView extends VerticalLayout {

    public MainView() {
        String username = ViewSupport.currentUsername();
        add(new H1("MuscleLab"));
        add(new Paragraph(username != null
                ? "Selamat datang, " + username + ". Pilih menu berikut:"
                : "Selamat datang di MuscleLab. Silakan login terlebih dahulu."));
        add(new HorizontalLayout(
                new RouterLink("Booking Personal Trainer", BookingView.class),
                new RouterLink("Riwayat & Booking", BookingView.class),
                new RouterLink("Jadwal Training (Trainer)", TrainingScheduleView.class),
                new RouterLink("Chatbot", ChatbotView.class),
                new RouterLink("Membership & Pembayaran", MembershipView.class),
                new RouterLink("Kelola Member (Admin)", MemberManagementView.class)));
                new RouterLink("Check-in Gym", CheckInView.class);
        add(new Button("Logout", event -> ViewSupport.logout()));
    }
}
