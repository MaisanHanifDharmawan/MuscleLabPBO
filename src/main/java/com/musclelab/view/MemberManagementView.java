package com.musclelab.view;

import com.musclelab.controller.AdminMemberController;
import com.musclelab.controller.AdminMemberController.MemberSummary;
import com.musclelab.model.MembershipType;
import com.musclelab.model.Payment;
import com.musclelab.model.PaymentStatus;
import com.musclelab.model.port.MemberInfo;
import com.musclelab.service.PaymentResult;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Kelola data member untuk admin (T4.3, acuan Gambar 10): tabel member,
 * ringkasan jumlah, pencarian/filter, aksi tambah/ubah/nonaktifkan,
 * dan refund pembayaran. Hanya ADMIN; password tidak pernah ditampilkan
 * atau dikelola di halaman ini (aturan #9).
 */
@Route("admin/members")
@PageTitle("Kelola Member - MuscleLab")
@RolesAllowed("ADMIN")
public class MemberManagementView extends VerticalLayout {

    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private final AdminMemberController adminMemberController;
    private final Paragraph summaryLabel = new Paragraph();
    private final TextField searchField = new TextField("Cari nama/email/ID");
    private final ComboBox<MembershipType> tipeFilter = new ComboBox<>("Filter tipe");
    private final ComboBox<String> statusFilter = new ComboBox<>("Filter status");
    private final Grid<MemberSummary> memberGrid = new Grid<>(MemberSummary.class, false);
    private final Grid<Payment> paymentGrid = new Grid<>(Payment.class, false);
    private final TextField memberIdField = new TextField("ID Member");
    private final TextField nameField = new TextField("Nama");
    private final TextField emailField = new TextField("Email");
    private final TextField phoneField = new TextField("Telepon");

    public MemberManagementView(AdminMemberController adminMemberController) {
        this.adminMemberController = adminMemberController;

        tipeFilter.setItems(MembershipType.values());
        tipeFilter.setPlaceholder("Semua tipe");
        statusFilter.setItems("ACTIVE", "INACTIVE", "EXPIRED", "SUSPENDED", "TANPA_MEMBERSHIP");
        statusFilter.setPlaceholder("Semua status");

        searchField.addValueChangeListener(e -> refreshMembers());
        tipeFilter.addValueChangeListener(e -> refreshMembers());
        statusFilter.addValueChangeListener(e -> refreshMembers());

        memberGrid.addColumn(s -> s.member().getMemberId()).setHeader("ID").setAutoWidth(true);
        memberGrid.addColumn(s -> s.member().getName()).setHeader("Nama").setAutoWidth(true);
        memberGrid.addColumn(s -> s.member().getEmail()).setHeader("Email").setAutoWidth(true);
        memberGrid.addColumn(s -> s.member().getPhone()).setHeader("Telepon").setAutoWidth(true);
        memberGrid.addColumn(s -> s.tipe() == null ? "-" : s.tipe().name()).setHeader("Tipe").setAutoWidth(true);
        memberGrid.addColumn(MemberSummary::statusMembership).setHeader("Status").setAutoWidth(true);
        memberGrid.addColumn(s -> s.member().isAktif() ? "Aktif" : "Nonaktif")
                .setHeader("Akun").setAutoWidth(true);
        memberGrid.asSingleSelect().addValueChangeListener(event -> {
            MemberSummary selected = event.getValue();
            if (selected != null) {
                memberIdField.setValue(selected.member().getMemberId());
                nameField.setValue(selected.member().getName());
                emailField.setValue(valueOrEmpty(selected.member().getEmail()));
                phoneField.setValue(valueOrEmpty(selected.member().getPhone()));
            }
        });

        paymentGrid.addColumn(Payment::getPaymentDate).setHeader("Tanggal").setAutoWidth(true);
        paymentGrid.addColumn(Payment::getMemberId).setHeader("Member").setAutoWidth(true);
        paymentGrid.addColumn(Payment::getPaymentMethod).setHeader("Metode").setAutoWidth(true);
        paymentGrid.addColumn(p -> RUPIAH.format(p.getAmount())).setHeader("Jumlah").setAutoWidth(true);
        paymentGrid.addColumn(Payment::getStatus).setHeader("Status").setAutoWidth(true);
        paymentGrid.addComponentColumn(payment -> {
            if (payment.getStatus() != PaymentStatus.SUCCESS) {
                return new Span("-");
            }
            return new Button("Refund", event -> refund(payment));
        }).setHeader("Aksi").setAutoWidth(true);

        Button addButton = new Button("Tambah", event -> manage("TAMBAH"));
        Button editButton = new Button("Ubah", event -> manage("UBAH"));
        Button deactivateButton = new Button("Nonaktifkan", event -> manage("HAPUS"));
        Button logoutButton = new Button("Logout", event -> ViewSupport.logout());

        add(new H2("Kelola Data Member"),
                summaryLabel,
                new HorizontalLayout(searchField, tipeFilter, statusFilter),
                memberGrid,
                new HorizontalLayout(memberIdField, nameField, emailField, phoneField),
                new HorizontalLayout(addButton, editButton, deactivateButton),
                new Paragraph("Password member tidak dikelola di halaman ini (disimpan terenkripsi oleh sistem login)."),
                new H2("Semua Pembayaran (Refund oleh Admin)"),
                paymentGrid,
                new HorizontalLayout(logoutButton));
        refreshMembers();
        refreshPayments();
    }

    private void manage(String aksi) {
        MemberInfo member = new MemberInfo(
                memberIdField.getValue(), nameField.getValue(), emailField.getValue(),
                phoneField.getValue(), true);
        try {
            MemberInfo saved = adminMemberController.manageDataMember(aksi, member);
            notify("Data member berhasil disimpan: " + saved.getMemberId(), true);
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
        refreshMembers();
    }

    private void refund(Payment payment) {
        try {
            PaymentResult result = adminMemberController.refundPayment(payment.getPaymentId());
            notify(result.message(), result.success());
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
        refreshMembers();
        refreshPayments();
    }

    private void refreshMembers() {
        try {
            List<MemberSummary> members = adminMemberController.viewAllMembers(
                    searchField.getValue(), tipeFilter.getValue(), statusFilter.getValue());
            memberGrid.setItems(members);
            List<MemberSummary> all = adminMemberController.viewAllMembers(null, null, null);
            long activeMemberships = all.stream().filter(MemberSummary::membershipActive).count();
            summaryLabel.setText("Total member: " + all.size()
                    + " | Membership aktif: " + activeMemberships
                    + " | Akun nonaktif: " + all.stream().filter(s -> !s.member().isAktif()).count());
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
    }

    private void refreshPayments() {
        try {
            paymentGrid.setItems(adminMemberController.listAllPayments());
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private String errorMessage(RuntimeException ex) {
        return ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "Terjadi kesalahan. Silakan coba lagi.";
    }

    private void notify(String message, boolean success) {
        Notification notification = new Notification(message, 6000);
        notification.addThemeVariants(
                success ? NotificationVariant.LUMO_SUCCESS : NotificationVariant.LUMO_ERROR);
        notification.open();
    }
}
