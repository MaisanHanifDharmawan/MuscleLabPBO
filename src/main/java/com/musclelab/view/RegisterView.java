package com.musclelab.view;

import com.musclelab.controller.AuthController;
import com.musclelab.controller.AuthResult;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("register")
@PageTitle("Daftar - MuscleLab")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    public RegisterView(AuthController authController) {
        TextField nama = new TextField("Nama lengkap");
        TextField username = new TextField("Username");
        EmailField email = new EmailField("Email");
        TextField telepon = new TextField("Nomor telepon");
        PasswordField password = new PasswordField("Password (minimal 8 karakter)");
        PasswordField konfirmasi = new PasswordField("Konfirmasi password");

        Button daftar = new Button("Daftar", e -> {
            AuthResult hasil = authController.register(nama.getValue(), username.getValue(),
                    email.getValue(), telepon.getValue(), password.getValue(), konfirmasi.getValue());
            Notification.show(hasil.message(), 6000, Notification.Position.MIDDLE);
            if (hasil.success()) {
                UI.getCurrent().navigate(LoginView.class);
            }
        });

        FormLayout form = new FormLayout(nama, username, email, telepon, password, konfirmasi);
        form.setMaxWidth("500px");

        setAlignItems(Alignment.CENTER);
        add(new H2("Daftar Member"), form, daftar,
                new RouterLink("Sudah punya akun? Login", LoginView.class));
    }
}
