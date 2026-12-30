package com.musclelab.config;

import com.musclelab.model.Admin;
import com.musclelab.model.Member;
import com.musclelab.model.PersonalTrainer;
import com.musclelab.model.User;
import com.musclelab.repository.UserRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data awal untuk demo lokal. Hanya aktif jika musclelab.seed.enabled=true
 * (env MUSCLELAB_SEED_ENABLED=true) dan tabel users masih kosong.
 * ID dan username sengaja sama dengan akun demo lama (member-1, member-2,
 * trainer-1..3) agar DemoMembershipSeeder dan view Anggota 2 dan 3 tetap cocok.
 * Password dari env MUSCLELAB_SEED_PASSWORD; bila kosong digenerate dan dicatat di log.
 */
@Component
@ConditionalOnProperty(name = "musclelab.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${musclelab.seed.password:}")
    private String seedPassword;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        boolean generated = seedPassword == null || seedPassword.isBlank();
        String raw = generated ? UUID.randomUUID().toString() : seedPassword;
        String hash = passwordEncoder.encode(raw);

        User[] akun = {
            new Admin("Admin MuscleLab", "FULL", "admin", "admin@musclelab.local", "081200000001"),
            new PersonalTrainer("trainer-1", "Adi Nugraha", "Latihan kekuatan",
                    "trainer-1", "trainer1@musclelab.local", "081200000002"),
            new PersonalTrainer("trainer-2", "Sari Wulandari", "Kardio dan kebugaran",
                    "trainer-2", "trainer2@musclelab.local", "081200000003"),
            new PersonalTrainer("trainer-3", "Budi Santoso", "Mobilitas dan pemulihan",
                    "trainer-3", "trainer3@musclelab.local", "081200000006"),
            new Member("member-1", "Member Satu", "member-1", "member1@musclelab.local", "081200000004"),
            new Member("member-2", "Member Dua", "member-2", "member2@musclelab.local", "081200000005")
        };
        for (User u : akun) {
            u.setPassword(hash);
            userRepository.save(u);
        }
        LOG.warn("Akun seed dibuat. Login: admin, trainer-1..3, member-1, member-2.");
        if (generated) {
            LOG.warn("Password seed digenerate (set MUSCLELAB_SEED_PASSWORD untuk menetapkannya): {}", raw);
        }
    }
}
