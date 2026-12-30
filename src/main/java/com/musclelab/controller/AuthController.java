package com.musclelab.controller;

import com.musclelab.model.Member;
import com.musclelab.service.AuthService;
import org.springframework.stereotype.Component;

/** Dipanggil langsung oleh view Vaadin (bukan REST controller). */
@Component
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public AuthResult register(String nama, String username, String email,
                               String nomorTelepon, String password, String konfirmasi) {
        try {
            Member m = authService.registerMember(nama, username, email, nomorTelepon, password, konfirmasi);
            return AuthResult.ok("Registrasi berhasil. Member ID Anda: " + m.getMemberId());
        } catch (IllegalArgumentException e) {
            return AuthResult.gagal(e.getMessage());
        }
    }
}
