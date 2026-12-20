package com.musclelab.ai;

import com.musclelab.model.Message;
import java.util.List;

/**
 * Mesin jawaban chatbot (abstraction + polymorphism, AGENTS.md 7.3).
 * Engine hanya menerima data read-only (string/history) — tidak ada akses
 * repository yang bisa menulis, sesuai guardrail T4.4.
 */
public interface AiEngine {

    String answer(String query, List<String> knowledgeBase, List<Message> history);
}
