package com.musclelab.controller;

import com.musclelab.model.AIChatbot;
import com.musclelab.service.ChatbotService;
import org.springframework.stereotype.Component;

/**
 * Controller chatbot (T4.6). Proposal menulis {@code chatbotController};
 * dipakai PascalCase Java {@code ChatbotController} (deviasi #3).
 *
 * <p>{@code Member.chatWithBot()} milik Anggota 1 belum ada di repo, sehingga
 * diimplementasikan sebagai facade di sini (deviasi #11).
 * TODO(T6.1): pindahkan ke {@code Member} asli saat tersedia.
 */
@Component
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    /** Membuka satu sesi chat baru untuk member. */
    public AIChatbot startSession(String memberId) {
        return chatbotService.startSession(memberId);
    }

    /** {@code Member.chatWithBot(pesan)} pada sesi yang sedang terbuka. */
    public String chatWithBot(AIChatbot chatbot, String message) {
        return chatbotService.chatWithBot(chatbot, message);
    }

    /** {@code Member.chatWithBot(pesan)} berdasarkan sessionId. */
    public String chatWithBot(String sessionId, String message) {
        return chatbotService.chatWithBot(sessionId, message);
    }
}
