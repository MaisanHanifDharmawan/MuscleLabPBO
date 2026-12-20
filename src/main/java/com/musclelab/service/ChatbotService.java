package com.musclelab.service;

import com.musclelab.ai.AiEngine;
import com.musclelab.ai.KnowledgeBaseBuilder;
import com.musclelab.model.AIChatbot;
import com.musclelab.repository.AIChatbotRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Layanan sesi chatbot (T4.5): satu sesi per pembukaan chat
 * (AGENTS.md 7.3 langkah 1). Chatbot hanya membaca knowledge base hasil
 * {@link KnowledgeBaseBuilder}; service ini tidak pernah meneruskan
 * repository booking/membership apa pun ke chatbot/engine.
 */
@Service
@Transactional
public class ChatbotService {

    private final AIChatbotRepository chatbotRepository;
    private final KnowledgeBaseBuilder knowledgeBaseBuilder;
    private final AiEngine aiEngine;

    public ChatbotService(AIChatbotRepository chatbotRepository,
                          KnowledgeBaseBuilder knowledgeBaseBuilder,
                          AiEngine aiEngine) {
        this.chatbotRepository = chatbotRepository;
        this.knowledgeBaseBuilder = knowledgeBaseBuilder;
        this.aiEngine = aiEngine;
    }

    /** Membuka sesi baru: satu {@link AIChatbot} baru dengan sessionId unik. */
    public AIChatbot startSession(String memberId) {
        AIChatbot chatbot = new AIChatbot(
                UUID.randomUUID().toString(),
                memberId,
                knowledgeBaseBuilder.build(),
                aiEngine);
        chatbot.setRepository(chatbotRepository);
        return chatbotRepository.save(chatbot);
    }

    /** Memuat sesi lama dari DB lalu mengikat ulang knowledge base + engine. */
    @Transactional(readOnly = true)
    public Optional<AIChatbot> getSession(String sessionId) {
        return chatbotRepository.findBySessionId(sessionId)
                .map(chatbot -> {
                    chatbot.attach(knowledgeBaseBuilder.build(), aiEngine, chatbotRepository);
                    return chatbot;
                });
    }

    /**
     * {@code Member.chatWithBot(pesan)}: meneruskan pesan ke
     * {@link AIChatbot#processQuery(String)} dan menyimpan percakapan (T4.5).
     */
    public String chatWithBot(AIChatbot chatbot, String message) {
        chatbot.attach(knowledgeBaseBuilder.build(), aiEngine, chatbotRepository);
        String answer = chatbot.processQuery(message);
        chatbot.saveConversation();
        return answer;
    }

    /** Varian berdasarkan sessionId untuk sesi yang dibuat pada pembukaan chat sebelumnya. */
    public String chatWithBot(String sessionId, String message) {
        AIChatbot chatbot = getSession(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Sesi chatbot tidak ditemukan: " + sessionId));
        return chatWithBot(chatbot, message);
    }
}
