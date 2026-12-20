package com.musclelab.repository;

import com.musclelab.model.Booking;
import com.musclelab.model.BookingStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, String> {

    List<Booking> findByMemberIdOrderBySessionDateDescSessionTimeDesc(String memberId);

    List<Booking> findByTrainerIdOrderBySessionDateAscSessionTimeAsc(String trainerId);

    List<Booking> findByTrainerIdAndStatusInOrderBySessionDateAscSessionTimeAsc(
            String trainerId, Collection<BookingStatus> statuses);

    boolean existsByTrainerIdAndSessionDateAndSessionTimeAndStatusIn(
            String trainerId, LocalDate sessionDate, String sessionTime, Collection<BookingStatus> statuses);
}
