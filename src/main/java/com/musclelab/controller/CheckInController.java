package com.musclelab.controller;

import com.musclelab.model.CheckInRecord;
import com.musclelab.service.CheckInService;
import java.util.List;
import org.springframework.stereotype.Component;

/** Dipanggil langsung oleh view Vaadin (bukan REST controller). */
@Component
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    public CheckInResult checkIn(String memberId) {
        try {
            CheckInRecord record = checkInService.checkIn(memberId);
            return CheckInResult.ok(record.getCheckInDetails());
        } catch (IllegalStateException | IllegalArgumentException e) {
            return CheckInResult.gagal(e.getMessage());
        }
    }

    public List<CheckInRecord> riwayat(String memberId) {
        return checkInService.riwayat(memberId);
    }
}
