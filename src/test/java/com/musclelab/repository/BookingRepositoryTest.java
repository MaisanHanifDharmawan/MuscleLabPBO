package com.musclelab.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.musclelab.ai.KnowledgeBaseBuilder;
import com.musclelab.ai.RuleBasedAiEngine;
import com.musclelab.model.AIChatbot;
import com.musclelab.model.Booking;
import com.musclelab.model.BookingStatus;
import com.musclelab.model.Message;
import com.musclelab.model.port.StubGymInfoProvider;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private AIChatbotRepository chatbotRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Test
    void saveAndFindByMemberAndConflictQueries() {
        LocalDate date = LocalDate.now().plusDays(2);
        Booking booking = new Booking("member-1", "trainer-1", date, "10:00", null);
        booking.createBooking();
        bookingRepository.save(booking);

        assertThat(bookingRepository.findByMemberIdOrderBySessionDateDescSessionTimeDesc("member-1"))
                .containsExactly(booking);
        assertThat(bookingRepository.existsByTrainerIdAndSessionDateAndSessionTimeAndStatusIn(
                "trainer-1", date, "10:00", List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)))
                .isTrue();
        assertThat(bookingRepository.existsByTrainerIdAndSessionDateAndSessionTimeAndStatusIn(
                "trainer-1", date, "11:00", List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)))
                .isFalse();
    }

    @Test
    void chatbotMessagesCascadePersistAndDelete() {
        AIChatbot chatbot = new AIChatbot(
                UUID.randomUUID().toString(), "member-1",
                new KnowledgeBaseBuilder(new StubGymInfoProvider()).build(),
                new RuleBasedAiEngine());
        chatbot.processQuery("Paket membership apa saja?");
        chatbotRepository.save(chatbot);

        String chatbotId = chatbot.getChatbotId();
        assertThat(messageRepository.findByChatbotChatbotIdOrderByTimestampAsc(chatbotId)).hasSize(2);

        chatbotRepository.deleteById(chatbotId);
        assertThat(messageRepository.findByChatbotChatbotIdOrderByTimestampAsc(chatbotId)).isEmpty();
        assertThat(messageRepository.findById(chatbot.getConversationHistory().get(0).getMessageId()))
                .isNotPresent();
    }
}
