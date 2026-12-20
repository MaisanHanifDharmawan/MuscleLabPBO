package com.musclelab.view;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;

/**
 * Verifikasi RBAC level view (T6.2/T7.1): MEMBER tidak dapat membuka
 * konfirmasi trainer dan TRAINER tidak dapat membuat booking atas nama
 * member. Penegakan runtime dilakukan Vaadin ViewAccessChecker dari
 * anotasi ini; ownership data tetap dicek ulang di BookingService.
 */
class ViewAccessAnnotationTest {

    @Test
    void bookingAndChatbotViews_areMemberOnly() {
        assertThat(BookingView.class.getAnnotation(RolesAllowed.class).value())
                .containsExactly("MEMBER");
        assertThat(ChatbotView.class.getAnnotation(RolesAllowed.class).value())
                .containsExactly("MEMBER");
    }

    @Test
    void trainingScheduleView_isTrainerOnly() {
        assertThat(TrainingScheduleView.class.getAnnotation(RolesAllowed.class).value())
                .containsExactly("TRAINER");
    }
}
