package com.musclelab.controller;

public record CheckInResult(boolean success, String message) {

    public static CheckInResult ok(String message) {
        return new CheckInResult(true, message);
    }

    public static CheckInResult gagal(String message) {
        return new CheckInResult(false, message);
    }
}
