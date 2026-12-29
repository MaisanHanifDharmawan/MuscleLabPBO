package com.musclelab.model.port;

import java.util.Objects;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Implementasi {@link CurrentUserProvider} dari Spring SecurityContext yang
 * sudah ada (konfigurasi demo Anggota 3). Nilai "anonim" diperlakukan
 * sebagai tidak ada pengguna login.
 */
@Component
public class SecurityCurrentUserProvider implements CurrentUserProvider {

    @Override
    public Optional<String> userId() {
        return currentAuthentication()
                .map(Authentication::getName)
                .filter(name -> !name.isBlank());
    }

    @Override
    public Optional<String> role() {
        return currentAuthentication()
                .flatMap(auth -> auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(Objects::nonNull)
                        .filter(a -> a.startsWith("ROLE_"))
                        .map(a -> a.substring("ROLE_".length()))
                        .findFirst());
    }

    private Optional<Authentication> currentAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return Optional.empty();
        }
        return Optional.of(authentication);
    }
}
