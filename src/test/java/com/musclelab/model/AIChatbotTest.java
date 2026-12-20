package com.musclelab.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.ai.KnowledgeBaseBuilder;
import com.musclelab.ai.RuleBasedAiEngine;
import com.musclelab.model.port.StubGymInfoProvider;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AIChatbotTest {

    private AIChatbot chatbot;

    @BeforeEach
    void setUp() {
        chatbot = new AIChatbot(
                UUID.randomUUID().toString(),
                "member-1",
                new KnowledgeBaseBuilder(new StubGymInfoProvider()).build(),
                new RuleBasedAiEngine());
    }

    @Test
    void processQuery_scheduleQuestion_returnsScheduleInfo() {
        assertThat(chatbot.processQuery("Jadwal buka jam berapa?")).contains("06:00");
    }

    @Test
    void processQuery_membershipQuestion_returnsMembershipInfo() {
        assertThat(chatbot.processQuery("Berapa harga paket membership?")).contains("Rp300.000");
    }

    @Test
    void processQuery_classQuestion_returnsClassInfo() {
        assertThat(chatbot.processQuery("Kelas yoga kapan saja?")).contains("Yoga");
    }

    @Test
    void processQuery_facilityQuestion_returnsFacilityInfo() {
        String answer = chatbot.processQuery("Fasilitas apa saja yang tersedia?");

        assertThat(answer)
                .isNotEqualTo(RuleBasedAiEngine.FALLBACK_MESSAGE)
                .containsAnyOf("Area", "Studio", "Ruang", "Kafe");
    }

    @Test
    void processQuery_changeDataRequest_isRefusedPolitely() {
        assertThat(chatbot.processQuery("Batalkan booking saya"))
                .isEqualTo(AIChatbot.CHANGE_DATA_REFUSAL);
        assertThat(chatbot.processQuery("Perpanjang membership saya"))
                .isEqualTo(AIChatbot.CHANGE_DATA_REFUSAL);
        assertThat(chatbot.processQuery("Ubah jadwal saya jadi besok"))
                .isEqualTo(AIChatbot.CHANGE_DATA_REFUSAL);
    }

    @Test
    void processQuery_outOfScopeQuestion_returnsGymOnlyFallback() {
        assertThat(chatbot.processQuery("Berikan resep masakan rendang"))
                .isEqualTo(RuleBasedAiEngine.FALLBACK_MESSAGE);
    }

    @Test
    void processQuery_blankQuery_returnsInvalidReplyAndStoresNothing() {
        assertThat(chatbot.processQuery("   ")).isEqualTo(AIChatbot.INVALID_MESSAGE_REPLY);
        assertThat(chatbot.getConversationHistory()).isEmpty();
    }

    @Test
    void processQuery_validQuery_storesUserAndBotMessages() {
        chatbot.processQuery("Paket membership ada apa saja?");

        assertThat(chatbot.getConversationHistory()).hasSize(2);
        assertThat(chatbot.getConversationHistory().get(0).getMessageType()).isEqualTo(MessageType.USER);
        assertThat(chatbot.getConversationHistory().get(0).getSenderId()).isEqualTo("member-1");
        assertThat(chatbot.getConversationHistory().get(1).getMessageType()).isEqualTo(MessageType.BOT);
        assertThat(chatbot.getConversationHistory().get(1).getSenderId()).isEqualTo(Message.BOT_SENDER_ID);
    }
}
