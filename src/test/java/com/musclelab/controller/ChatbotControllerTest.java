package com.musclelab.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.model.AIChatbot;
import com.musclelab.repository.AIChatbotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ChatbotControllerTest {

    @Autowired
    private ChatbotController chatbotController;

    @Autowired
    private AIChatbotRepository chatbotRepository;

    @BeforeEach
    void clean() {
        chatbotRepository.deleteAll();
    }

    @Test
    void chatWithBot_answersGymInfoQuestionAndRecordsHistory() {
        AIChatbot session = chatbotController.startSession("member-1");

        String answer = chatbotController.chatWithBot(session, "Kelas yoga kapan saja?");

        assertThat(answer).contains("Yoga");
        assertThat(session.getConversationHistory()).hasSize(2);
    }

    @Test
    void chatWithBot_changeDataRequest_isRefused() {
        AIChatbot session = chatbotController.startSession("member-1");

        String answer = chatbotController.chatWithBot(session, "Tolong batalkan booking saya");

        assertThat(answer).isEqualTo(AIChatbot.CHANGE_DATA_REFUSAL);
    }
}
