package com.musclelab.view;

import com.musclelab.controller.MembershipController;
import com.musclelab.model.Invoice;
import com.musclelab.model.Membership;
import com.musclelab.model.Payment;
import com.musclelab.service.MembershipChoice;
import com.musclelab.service.MembershipPlan;
import com.musclelab.service.PaymentResult;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import jakarta.annotation.security.RolesAllowed;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Halaman paket, pembayaran, riwayat, dan invoice member (T4.1/T4.2,
 * acuan Lampiran Gambar 3). Hanya MEMBER; semua data dibatasi milik sendiri
 * dan pesan error ditampilkan jelas dalam Bahasa Indonesia (T5.3).
 * Pembayaran bersifat simulasi — tidak ada data kartu apa pun yang diminta.
 */
@Route("membership")
@PageTitle("Membership - MuscleLab")
@RolesAllowed("MEMBER")
public class MembershipView extends VerticalLayout {

    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private final MembershipController membershipController;
    private final Paragraph statusLabel = new Paragraph();
    private final ComboBox<String> methodCombo = new ComboBox<>("Metode pembayaran (simulasi)");
    private final Grid<Payment> paymentGrid = new Grid<>(Payment.class, false);
    private final Grid<Invoice> invoiceGrid = new Grid<>(Invoice.class, false);

    public MembershipView(MembershipController membershipController) {
        this.membershipController = membershipController;

        Grid<MembershipPlan> planGrid = new Grid<>(MembershipPlan.class, false);
        planGrid.addColumn(p -> p.nama() + " (" + p.tipe() + ")").setHeader("Paket").setAutoWidth(true);
        planGrid.addColumn(p -> RUPIAH.format(p.hargaPerBulan())).setHeader("Harga/bulan").setAutoWidth(true);
        planGrid.addColumn(MembershipPlan::durasiBulan).setHeader("Durasi (bulan)").setAutoWidth(true);
        planGrid.addColumn(p -> String.join(", ", p.benefits())).setHeader("Benefit").setAutoWidth(true);
        planGrid.addColumn(p -> RUPIAH.format(p.totalPrice())).setHeader("Total").setAutoWidth(true);
        planGrid.addComponentColumn(plan -> new Button("Pilih Paket", event -> pilihPaket(plan)))
                .setHeader("Aksi").setAutoWidth(true);
        planGrid.setItems(membershipController.listPlans());

        methodCombo.setItems("BANK_TRANSFER", "E_WALLET", "CARD");
        methodCombo.setItemLabelGenerator(m -> switch (m) {
            case "BANK_TRANSFER" -> "Transfer Bank";
            case "E_WALLET" -> "E-Wallet";
            default -> "Kartu (simulasi)";
        });
        methodCombo.setValue("BANK_TRANSFER");

        Button payButton = new Button("Bayar Sekarang", event -> bayar());
        Button logoutButton = new Button("Logout", event -> ViewSupport.logout());

        configurePaymentGrid();
        configureInvoiceGrid();

        add(new H2("Membership & Pembayaran"), statusLabel, planGrid,
                new HorizontalLayout(methodCombo, payButton),
                new H2("Riwayat Pembayaran"), paymentGrid,
                new H2("Invoice Saya"), invoiceGrid,
                new HorizontalLayout(logoutButton));
        refreshAll();
    }

    private void pilihPaket(MembershipPlan plan) {
        try {
            MembershipChoice choice = membershipController.pilihMembership(
                    ViewSupport.currentUsername(), plan.tipe());
            notify(choice.renewal()
                    ? "Anda sudah memiliki membership aktif. Pembayaran berikutnya akan memperpanjang masa aktif."
                    : "Paket " + plan.nama() + " dipilih. Silakan lanjutkan pembayaran.", true);
            refreshAll();
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
    }

    private void bayar() {
        try {
            PaymentResult result = membershipController.bayarSekarang(
                    ViewSupport.currentUsername(), methodCombo.getValue());
            notify(result.message(), result.success());
        } catch (RuntimeException ex) {
            notify(errorMessage(ex), false);
        }
        refreshAll();
    }

    private void configurePaymentGrid() {
        paymentGrid.addColumn(Payment::getPaymentDate).setHeader("Tanggal").setAutoWidth(true);
        paymentGrid.addColumn(Payment::getPaymentMethod).setHeader("Metode").setAutoWidth(true);
        paymentGrid.addColumn(p -> RUPIAH.format(p.getAmount())).setHeader("Jumlah").setAutoWidth(true);
        paymentGrid.addColumn(Payment::getStatus).setHeader("Status").setAutoWidth(true);
    }

    private void configureInvoiceGrid() {
        invoiceGrid.addColumn(Invoice::getInvoiceDate).setHeader("Tanggal").setAutoWidth(true);
        invoiceGrid.addColumn(i -> RUPIAH.format(i.getTotalAmount())).setHeader("Total").setAutoWidth(true);
        invoiceGrid.addComponentColumn(invoice -> new HorizontalLayout(
                downloadAnchor(invoice, "CSV", "text/csv"),
                downloadAnchor(invoice, "TXT", "text/plain")))
                .setHeader("Unduh").setAutoWidth(true);
    }

    private Anchor downloadAnchor(Invoice invoice, String format, String contentType) {
        try {
            File file = membershipController.eksporInvoice(
                    invoice.getInvoiceId(), ViewSupport.currentUsername(), format);
            byte[] bytes = Files.readAllBytes(file.toPath());
            StreamResource resource = new StreamResource(
                    "invoice-" + invoice.getInvoiceId() + "." + format.toLowerCase(),
                    () -> new ByteArrayInputStream(bytes));
            resource.setContentType(contentType);
            return new Anchor(resource, format);
        } catch (RuntimeException | java.io.IOException ex) {
            return new Anchor("#", format + " (gagal)");
        }
    }

    private void refreshAll() {
        String memberId = ViewSupport.currentUsername();
        membershipController.getMembershipSaya(memberId).ifPresentOrElse(
                membership -> statusLabel.setText("Membership Anda: " + membership.getMembershipDetails()
                        + (membership.isActive() ? " (AKTIF)" : " (belum aktif)")),
                () -> statusLabel.setText("Anda belum memiliki membership. Pilih paket di bawah untuk memulai."));
        paymentGrid.setItems(memberId == null ? List.<Payment>of()
                : membershipController.riwayatPembayaran(memberId));
        invoiceGrid.setItems(memberId == null ? List.<Invoice>of()
                : membershipController.riwayatInvoice(memberId));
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
