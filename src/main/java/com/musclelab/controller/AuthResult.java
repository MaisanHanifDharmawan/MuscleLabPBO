package com.musclelab.controller;

/** Hasil operasi autentikasi untuk ditampilkan di view. */
public record AuthResult(boolean success, String message) {

    public static AuthResult ok(String message) {
        return new AuthResult(true, message);
    }

    public static AuthResult gagal(String message) {
        return new AuthResult(false, message);
    }
}
