package com.musclelab.config;

import com.vaadin.flow.spring.security.VaadinWebSecurity;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Konfigurasi keamanan demo untuk modul ini (T6.2).
 * TODO(T6.1): konfigurasi keamanan global adalah milik Anggota 1 — ganti /
 * gabungkan dengan konfigurasi asli tim saat class {@code User} tersedia.
 *
 * <p>Password akun demo tidak pernah di-hardcode: diambil dari environment
 * variable {@code DEMO_MEMBER_PASSWORD}/{@code DEMO_TRAINER_PASSWORD};
 * bila kosong, password acak digenerate dan ditulis ke log startup
 * (hanya untuk pengembangan/demo lokal).
 *
 * <p>Username demo sengaja sama dengan id bisnisnya: member {@code member-1}
 * berperan MEMBER, trainer {@code trainer-1}/{@code trainer-2} berperan
 * TRAINER, sehingga view dapat memetakan principal ke memberId/trainerId.
 * Otorisasi tetap dicek ulang di server pada setiap operasi (BookingService).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig extends VaadinWebSecurity {

    private static final Logger LOG = LoggerFactory.getLogger(SecurityConfig.class);

    @Value("${musclelab.demo.member-username:member-1}")
    private String memberUsername;

    @Value("${musclelab.demo.member-password:}")
    private String memberPassword;

    @Value("${musclelab.demo.trainer-username:trainer-1}")
    private String trainerUsername;

    @Value("${musclelab.demo.trainer-password:}")
    private String trainerPassword;

    @Value("${musclelab.demo.trainer2-username:trainer-2}")
    private String trainer2Username;

    @Value("${musclelab.demo.admin-username:admin-1}")
    private String adminUsername;

    @Value("${musclelab.demo.admin-password:}")
    private String adminPassword;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        String memberRaw = passwordOrGenerated(memberPassword, memberUsername);
        String trainerRaw = passwordOrGenerated(trainerPassword, trainerUsername);
        return new InMemoryUserDetailsManager(
                User.withUsername(memberUsername)
                        .password(passwordEncoder.encode(memberRaw))
                        .roles("MEMBER")
                        .build(),
                User.withUsername(trainerUsername)
                        .password(passwordEncoder.encode(trainerRaw))
                        .roles("TRAINER")
                        .build(),
                User.withUsername(trainer2Username)
                        .password(passwordEncoder.encode(trainerRaw))
                        .roles("TRAINER")
                        .build(),
                User.withUsername(adminUsername)
                        .password(passwordEncoder.encode(passwordOrGenerated(adminPassword, adminUsername)))
                        .roles("ADMIN")
                        .build());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        super.configure(http);
        setLoginView(http, com.musclelab.view.LoginView.class);
    }

    private String passwordOrGenerated(String configured, String username) {
        if (configured != null && !configured.isBlank()) {
            return configured;
        }
        String generated = UUID.randomUUID().toString();
        LOG.warn("Password demo untuk akun {} digenerate (set env DEMO_*_PASSWORD untuk menetapkannya): {}",
                username, generated);
        return generated;
    }
}
