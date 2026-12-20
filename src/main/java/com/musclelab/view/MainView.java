package com.musclelab.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

/**
 * Placeholder halaman utama untuk verifikasi Fase 0 (T0.1).
 * TODO(Fase 5): ganti dengan BookingView / TrainingScheduleView / ChatbotView.
 */
@Route("")
public class MainView extends VerticalLayout {

    public MainView() {
        add(new H1("MuscleLab"));
        add(new Paragraph("Aplikasi berjalan. Modul booking, konfirmasi sesi, dan AI chatbot "
                + "dikerjakan bertahap sesuai AGENTS.md (Fase 1-5)."));
    }
}
