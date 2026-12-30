package com.musclelab.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.musclelab.model.Admin;
import com.musclelab.model.Member;
import com.musclelab.model.PersonalTrainer;
import com.musclelab.model.User;
import com.musclelab.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

/** Akun kini dimuat dari database (menggantikan tes akun demo in-memory). */
@SpringBootTest
@Transactional
class SecurityConfigTest {

    private static final String PASSWORD = "rahasia123";

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    private <T extends User> T simpan(T user) {
        user.setPassword(passwordEncoder.encode(PASSWORD));
        return userRepository.save(user);
    }

    private boolean punyaRole(UserDetails d, String role) {
        return d.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    @Test
    void memberDimuatDenganRoleMemberDanPasswordTerenkripsi() {
        Member m = simpan(new Member("Budi", "budi-uji", "budi-uji@mail.com", "081234567890"));

        UserDetails d = userDetailsService.loadUserByUsername("budi-uji@mail.com");

        assertEquals(m.getMemberId(), d.getUsername());
        assertTrue(punyaRole(d, "MEMBER"));
        assertNotEquals(PASSWORD, d.getPassword());
        assertTrue(passwordEncoder.matches(PASSWORD, d.getPassword()));
    }

    @Test
    void memberBisaDimuatLewatUsernameDanMemberId() {
        Member m = simpan(new Member("Ani", "ani-uji", "ani-uji@mail.com", "081234567891"));

        assertEquals(m.getMemberId(), userDetailsService.loadUserByUsername("ani-uji").getUsername());
        assertEquals(m.getMemberId(), userDetailsService.loadUserByUsername(m.getMemberId()).getUsername());
    }

    @Test
    void adminDimuatDenganRoleAdmin() {
        Admin a = simpan(new Admin("Admin Uji", "FULL", "admin-uji", "admin-uji@mail.com", "081200000009"));

        UserDetails d = userDetailsService.loadUserByUsername("admin-uji");

        assertEquals(a.getAdminId(), d.getUsername());
        assertTrue(punyaRole(d, "ADMIN"));
    }

    @Test
    void trainerDimuatDenganRoleTrainer() {
        PersonalTrainer t = simpan(new PersonalTrainer("Coach", "Strength", "coach-uji", "coach-uji@mail.com", "081200000010"));

        UserDetails d = userDetailsService.loadUserByUsername(t.getTrainerId());

        assertEquals(t.getTrainerId(), d.getUsername());
        assertTrue(punyaRole(d, "TRAINER"));
    }

    @Test
    void akunTidakAdaMelemparException() {
        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("tidak-ada@mail.com"));
    }
}
