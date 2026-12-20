package com.musclelab.ai;

import com.musclelab.model.Message;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Engine default berbasis kata kunci (T4.1): mencocokkan kata pada pertanyaan
 * dengan entri knowledge base, tanpa API eksternal/API key.
 * Bila tidak ada yang cocok, menjawab bahwa chatbot hanya melayani info gym.
 */
@Component
public class RuleBasedAiEngine implements AiEngine {

    public static final String FALLBACK_MESSAGE =
            "Maaf, saya hanya bisa membantu informasi fasilitas, program latihan, "
                    + "jadwal, dan paket membership MuscleLab. "
                    + "Coba tanyakan misalnya jadwal kelas atau paket membership.";

    @Override
    public String answer(String query, List<String> knowledgeBase, List<Message> history) {
        if (query == null || knowledgeBase == null || knowledgeBase.isEmpty()) {
            return FALLBACK_MESSAGE;
        }
        Set<String> queryWords = keywordsOf(query);
        String bestEntry = null;
        int bestScore = 0;
        for (String entry : knowledgeBase) {
            int score = 0;
            for (String word : keywordsOf(stripPrefix(entry))) {
                if (queryWords.contains(word)) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestEntry = entry;
            }
        }
        if (bestEntry == null || bestScore == 0) {
            return FALLBACK_MESSAGE;
        }
        return stripPrefix(bestEntry);
    }

    static String stripPrefix(String entry) {
        int colon = entry.indexOf(':');
        return colon >= 0 && colon <= 12 ? entry.substring(colon + 1).trim() : entry;
    }

    private Set<String> keywordsOf(String text) {
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(word -> word.length() > 3)
                .collect(Collectors.toSet());
    }
}
