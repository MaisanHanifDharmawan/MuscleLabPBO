package com.musclelab.repository;

import com.musclelab.model.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, String> {

    List<Message> findByChatbotChatbotIdOrderByTimestampAsc(String chatbotId);
}
