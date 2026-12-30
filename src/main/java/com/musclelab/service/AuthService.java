package com.musclelab.service;

import com.musclelab.model.Member;
import com.musclelab.repository.MemberRepository;
import com.musclelab.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final int MIN_PASSWORD = 8;

    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       MemberRepository memberRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Registrasi Member. Melempar IllegalArgumentException berisi pesan untuk UI. */
    @Transactional
    public Member registerMember(String nama, String username, String email,
                                 String nomorTelepon, String password, String konfirmasi) {
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new IllegalArgumentException("Password minimal " + MIN_PASSWORD + " karakter");
        }
        if (!password.equals(konfirmasi)) {
            throw new IllegalArgumentException("Konfirmasi password tidak sama");
        }
        String emailBersih = email == null ? "" : email.trim().toLowerCase();
        String usernameBersih = username == null ? "" : username.trim();

        // Setter melempar IllegalArgumentException dengan pesan yang spesifik.
        Member member = new Member(nama, usernameBersih, emailBersih, nomorTelepon);
        member.setNamaMember(nama);
        member.setUsername(usernameBersih);
        member.setEmail(emailBersih);
        member.setNomorTelepon(nomorTelepon);

        if (userRepository.existsByEmailIgnoreCase(emailBersih)) {
            throw new IllegalArgumentException("Email sudah terdaftar");
        }
        if (userRepository.existsByUsernameIgnoreCase(usernameBersih)) {
            throw new IllegalArgumentException("Username sudah dipakai");
        }

        member.setPassword(passwordEncoder.encode(password));
        if (!member.register()) {
            throw new IllegalArgumentException("Data registrasi tidak lengkap atau tidak valid");
        }
        try {
            return memberRepository.save(member);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Email atau username sudah terdaftar");
        }
    }
}
