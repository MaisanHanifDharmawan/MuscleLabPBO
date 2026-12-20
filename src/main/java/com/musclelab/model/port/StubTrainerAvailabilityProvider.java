package com.musclelab.model.port;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Stub sementara (T1.1).
 * TODO(T6.1): ganti dengan implementasi asli Anggota 1 ({@code PersonalTrainer.availability})
 * dan Anggota 4 ({@code Schedule}).
 *
 * <p>Jadwal dummy: setiap trainer tersedia tiap hari pukul 07:00-20:00 per jam,
 * kecuali slot tetap berikut (untuk mendemokan penolakan + saran slot alternatif):
 * {@code trainer-2} tidak tersedia pukul 10:00, {@code trainer-1} tidak tersedia pukul 07:00.
 */
@Component
public class StubTrainerAvailabilityProvider implements TrainerAvailabilityProvider {

    static final int FIRST_HOUR = 7;
    static final int LAST_HOUR = 20;

    @Override
    public boolean isAvailable(String trainerId, LocalDate date, String time) {
        if (trainerId == null || date == null || time == null) {
            return false;
        }
        if (!isHourlySlot(time)) {
            return false;
        }
        if ("trainer-2".equals(trainerId) && "10:00".equals(time)) {
            return false;
        }
        return !("trainer-1".equals(trainerId) && "07:00".equals(time));
    }

    @Override
    public List<TimeSlot> suggestSlots(String trainerId, LocalDate date) {
        List<TimeSlot> result = new ArrayList<>();
        LocalDate day = date;
        while (result.size() < 3 && day != null) {
            for (int hour = FIRST_HOUR; hour <= LAST_HOUR && result.size() < 3; hour++) {
                String time = String.format("%02d:00", hour);
                if (isAvailable(trainerId, day, time)) {
                    result.add(new TimeSlot(day, time));
                }
            }
            day = day.plusDays(1);
        }
        return result;
    }

    private boolean isHourlySlot(String time) {
        try {
            int hour = Integer.parseInt(time.split(":")[0]);
            return hour >= FIRST_HOUR && hour <= LAST_HOUR && time.endsWith(":00");
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
