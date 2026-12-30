package com.musclelab.repository;

import com.musclelab.model.CheckInRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckInRecordRepository extends JpaRepository<CheckInRecord, String> {

    List<CheckInRecord> findByMember_MemberIdOrderByCheckInDateDescCheckInTimeDesc(String memberId);
}
