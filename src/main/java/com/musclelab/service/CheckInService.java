package com.musclelab.service;

import com.musclelab.model.CheckInRecord;
import com.musclelab.model.Member;
import com.musclelab.model.Membership;
import com.musclelab.repository.CheckInRecordRepository;
import com.musclelab.repository.MemberRepository;
import com.musclelab.repository.MembershipRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckInService {

    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final CheckInRecordRepository checkInRecordRepository;

    public CheckInService(MemberRepository memberRepository,
                          MembershipRepository membershipRepository,
                          CheckInRecordRepository checkInRecordRepository) {
        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.checkInRecordRepository = checkInRecordRepository;
    }

    /** Aturan bisnis 2: check-in hanya jika membership aktif dan terverifikasi. */
    @Transactional
    public CheckInRecord checkIn(String memberId) {
        Member member = memberRepository.findByMemberId(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member tidak ditemukan"));
        Membership membership = membershipRepository.findByMemberId(memberId).orElse(null);
        CheckInRecord record = member.checkInGym(membership);
        if (!record.isVerificationStatus()) {
            throw new IllegalStateException("Check-in ditolak: membership tidak aktif");
        }
        return checkInRecordRepository.save(record);
    }

    @Transactional(readOnly = true)
    public List<CheckInRecord> riwayat(String memberId) {
        return checkInRecordRepository.findByMember_MemberIdOrderByCheckInDateDescCheckInTimeDesc(memberId);
    }
}
