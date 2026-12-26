package com.musclelab.model;

import com.musclelab.model.contract.Verifiable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "check_in_records")
public class CheckInRecord implements Verifiable {

    @Id
    @Column(name = "check_in_id", length = 36)
    private String checkInId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_ref")
    private Member member; // merealisasikan atribut memberId + agregasi

    private LocalDate checkInDate;

    private LocalTime checkInTime;

    private String location;

    private boolean verificationStatus;

    protected CheckInRecord() {
    }

    public CheckInRecord(Member member) {
        this.checkInId = UUID.randomUUID().toString();
        this.member = member;
    }

    /** Dependency <<use>> ke Membership. */
    @Override
    public boolean verify() {
        Membership membership = member.getMembership();
        return membership != null && membership.isActive();
    }

    /** Dicatat hanya jika membership aktif. */
    public boolean recordCheckIn() {
        if (!verify()) {
            verificationStatus = false;
            return false;
        }
        checkInDate = LocalDate.now();
        checkInTime = LocalTime.now().withNano(0);
        verificationStatus = true;
        return true;
    }

    public String getCheckInDetails() {
        if (!verificationStatus) {
            return "Check-in ditolak: membership tidak aktif";
        }
        return "Member " + member.getMemberId() + " check-in pada " + checkInDate + " " + checkInTime;
    }

    public String getCheckInId() {
        return checkInId;
    }

    public String getMemberId() {
        return member.getMemberId();
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalTime getCheckInTime() {
        return checkInTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isVerificationStatus() {
        return verificationStatus;
    }
}
