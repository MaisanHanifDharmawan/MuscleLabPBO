package com.musclelab.view;

import com.musclelab.controller.ChatbotController;
import com.musclelab.model.AIChatbot;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

/**
 * Halaman AI chatbot (T5.4, acuan Gambar 13): bubble chat, tombol saran
 * cepat, dan input teks. Satu sesi chatbot dibuat per pembukaan halaman ini
 * (T4.5). Hanya peran MEMBER (T6.2); chatbot read-only (guardrail T4.4).
 */
@Route("chatbot")
@PageTitle("Chatbot - MuscleLab")
@RolesAllowed("MEMBER")
public class ChatbotView extends VerticalLayout {

    private final ChatbotController chatbotController;
    private final AIChatbot chatbot;
    private final VerticalLayout conversation = new VerticalLayout();
    private final TextField messageInput = new TextField();

    public ChatbotView(ChatbotController chatbotController) {
        this.chatbotController = chatbotController;
        this.chatbot = chatbotController.startSession(ViewSupport.currentUsername());

        conversation.setWidth("720px");
        conversation.setMaxHeight("55vh");
        conversation.getStyle().set("overflow-y", "auto");
        conversation.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)");
        conversation.getStyle().set("border-radius", "var(--lumo-border-radius-m)");
        conversation.getStyle().set("padding", "12px");

        messageInput.setPlaceholder("Tanya tentang jadwal, paket membership, program latihan, atau fasilitas...");
        messageInput.setWidth("560px");
        messageInput.addKeyPressListener(Key.ENTER, event -> sendCurrentMessage());

        Button sendButton = new Button("Kirim", event -> sendCurrentMessage());

        HorizontalLayout quickSuggestions = new HorizontalLayout(
                suggestionButton("Jadwal kelas hari ini?"),
                suggestionButton("Paket membership apa saja?"),
                suggestionButton("Program latihan yang tersedia?"),
                suggestionButton("Fasilitas apa saja?"));

        add(new H2("Asisten MuscleLab"), conversation, quickSuggestions,
                new HorizontalLayout(messageInput, sendButton),
                new HorizontalLayout(new Button("Logout", event -> ViewSupport.logout())));

        appendBubble("Halo! Saya asisten MuscleLab. Saya bisa membantu info jadwal, paket membership, "
                + "program latihan, dan fasilitas. Untuk booking atau perubahan sesi, silakan gunakan menu Booking.", false);
        messageInput.focus();
    }

    private Button suggestionButton(String question) {
        return new Button(question, event -> send(question));
    }

    private void sendCurrentMessage() {
        String text = messageInput.getValue();
        if (text == null || text.isBlank()) {
            Notification notification = new Notification(
                    "Pesan kosong. Silakan tulis pertanyaan terlebih dahulu.", 4000);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            notification.open();
            return;
        }
        messageInput.clear();
        send(text);
    }

    private void send(String text) {
        appendBubble(text, true);
        String answer;
        try {
            answer = chatbotController.chatWithBot(chatbot, text);
        } catch (RuntimeException ex) {
            answer = "Maaf, terjadi kesalahan saat memproses pesan Anda. Silakan coba lagi.";
        }
        appendBubble(answer, false);
    }

    private void appendBubble(String text, boolean fromUser) {
        Paragraph bubble = new Paragraph(text);
        bubble.getStyle().set("white-space", "pre-line");
        bubble.getStyle().set("margin", "4px 0");
        bubble.getStyle().set("padding", "8px 12px");
        bubble.getStyle().set("border-radius", "12px");
        bubble.getStyle().set("max-width", "80%");
        if (fromUser) {
            bubble.getStyle().set("background", "var(--lumo-primary-color-10pct)");
            bubble.getStyle().set("align-self", "flex-end");
        } else {
            bubble.getStyle().set("background", "var(--lumo-contrast-10pct)");
            bubble.getStyle().set("align-self", "flex-start");
        }
        conversation.add(bubble);
    }
}
