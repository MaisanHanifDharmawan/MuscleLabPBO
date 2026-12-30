package com.musclelab.service;

import com.musclelab.model.Admin;
import com.musclelab.model.Member;
import com.musclelab.model.PersonalTrainer;
import com.musclelab.model.User;
import com.musclelab.repository.AdminRepository;
import com.musclelab.repository.MemberRepository;
import com.musclelab.repository.PersonalTrainerRepository;
import com.musclelab.repository.UserRepository;
import java.util.Optional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Memuat akun dari database. Login boleh memakai email, username, Member ID,
 * Trainer ID, atau Admin ID. Username pada principal diisi ID bisnis
 * (memberId/trainerId/adminId) agar view modul lain tetap bisa memetakan
 * principal ke memberId/trainerId.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final PersonalTrainerRepository trainerRepository;
    private final AdminRepository adminRepository;

    public UserDetailsServiceImpl(UserRepository userRepository,
                                  MemberRepository memberRepository,
                                  PersonalTrainerRepository trainerRepository,
                                  AdminRepository adminRepository) {
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        User user = cariUser(identifier)
                .orElseThrow(() -> new UsernameNotFoundException("Akun tidak ditemukan"));
        return org.springframework.security.core.userdetails.User
                .withUsername(idBisnis(user))
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!user.login()) // polymorphism: aturan login per peran
                .build();
    }

    private Optional<User> cariUser(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String id = identifier.trim();
        Optional<User> hasil = userRepository.findByEmailIgnoreCase(id);
        if (hasil.isEmpty()) {
            hasil = userRepository.findByUsernameIgnoreCase(id);
        }
        if (hasil.isEmpty()) {
            hasil = memberRepository.findByMemberId(id).map(User.class::cast);
        }
        if (hasil.isEmpty()) {
            hasil = trainerRepository.findByTrainerId(id).map(User.class::cast);
        }
        if (hasil.isEmpty()) {
            hasil = adminRepository.findByAdminId(id).map(User.class::cast);
        }
        return hasil;
    }

    private String idBisnis(User user) {
        if (user instanceof Member m) {
            return m.getMemberId();
        }
        if (user instanceof PersonalTrainer t) {
            return t.getTrainerId();
        }
        if (user instanceof Admin a) {
            return a.getAdminId();
        }
        return user.getUsername();
    }
}
