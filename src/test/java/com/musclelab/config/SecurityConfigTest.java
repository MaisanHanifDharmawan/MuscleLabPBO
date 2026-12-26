package com.musclelab.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class SecurityConfigTest {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void demoMemberHasMemberRoleAndEncodedPassword() {
        UserDetails member = userDetailsService.loadUserByUsername("member-1");

        assertThat(member.getAuthorities())
                .extracting(Object::toString)
                .containsExactly("ROLE_MEMBER");
        assertThat(member.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("password-salah", member.getPassword())).isFalse();
    }

    @Test
    void demoAdminHasAdminRole() {
        assertThat(userDetailsService.loadUserByUsername("admin-1").getAuthorities())
                .extracting(Object::toString)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void demoTrainersHaveTrainerRole() {
        assertThat(userDetailsService.loadUserByUsername("trainer-1").getAuthorities())
                .extracting(Object::toString)
                .containsExactly("ROLE_TRAINER");
        assertThat(userDetailsService.loadUserByUsername("trainer-2").getAuthorities())
                .extracting(Object::toString)
                .containsExactly("ROLE_TRAINER");
    }
}
