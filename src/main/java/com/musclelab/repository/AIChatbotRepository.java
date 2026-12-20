package com.musclelab.repository;

import com.musclelab.model.AIChatbot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AIChatbotRepository extends JpaRepository<AIChatbot, String> {

    Optional<AIChatbot> findBySessionId(String sessionId);

    List<AIChatbot> findByMemberIdOrderByCreatedAtDesc(String memberId);
}
