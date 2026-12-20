package com.musclelab.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Helper kecil bersama untuk view Vaadin: principal aktif saat ini dan logout.
 * Username demo sama dengan id bisnis (memberId/trainerId), lihat SecurityConfig.
 */
final class ViewSupport {

    private ViewSupport() {
    }

    static String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return authentication.getName();
    }

    static void logout() {
        SecurityContextHolder.clearContext();
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null && session.getSession() != null) {
            session.getSession().invalidate();
        }
        UI ui = UI.getCurrent();
        if (ui != null) {
            ui.navigate("login");
        }
    }
}
