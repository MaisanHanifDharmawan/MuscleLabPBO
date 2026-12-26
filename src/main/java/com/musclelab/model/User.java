package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password; // hash BCrypt, bukan teks asli

    @Column(nullable = false, unique = true)
    private String email;

    private String nomorTelepon;

    protected User() {
    }

    protected User(String username, String email, String nomorTelepon) {
        this.userId = UUID.randomUUID().toString();
        this.username = username;
        this.email = email;
        this.nomorTelepon = nomorTelepon;
    }

    // Perilaku berbeda per peran (polymorphism)
    public abstract boolean login();

    public abstract List<Schedule> viewSchedule();

    public abstract Role getRole();

    public void logout() {
        // Sesi diakhiri oleh Spring Security/Vaadin.
    }

    public void updateProfile(String email, String nomorTelepon) {
        setEmail(email);
        setNomorTelepon(nomorTelepon);
    }

    protected static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    protected static boolean isValidEmail(String e) {
        return !isBlank(e) && e.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    protected static boolean isValidPhone(String p) {
        return !isBlank(p) && p.matches("^[0-9]{8,15}$");
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (isBlank(username)) {
            throw new IllegalArgumentException("Username tidak boleh kosong");
        }
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    /** Terima HASH password (di-encode BCrypt oleh service), bukan teks asli. */
    public void setPassword(String hashedPassword) {
        if (isBlank(hashedPassword)) {
            throw new IllegalArgumentException("Password tidak boleh kosong");
        }
        this.password = hashedPassword;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Format email tidak valid");
        }
        this.email = email;
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public void setNomorTelepon(String nomorTelepon) {
        if (!isValidPhone(nomorTelepon)) {
            throw new IllegalArgumentException("Nomor telepon harus 8-15 digit angka");
        }
        this.nomorTelepon = nomorTelepon;
    }
}
