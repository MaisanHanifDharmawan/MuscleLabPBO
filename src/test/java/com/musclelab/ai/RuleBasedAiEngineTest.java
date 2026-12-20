package com.musclelab.ai;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class RuleBasedAiEngineTest {

    private final RuleBasedAiEngine engine = new RuleBasedAiEngine();

    private final List<String> knowledgeBase = List.of(
            "JADWAL: Gym buka pukul 06:00-21:00",
            "KELAS: Yoga setiap Senin pukul 07:00",
            "FASILITAS: Kolam renang dan sauna");

    @Test
    void answer_matchingKeywords_returnsBestEntryWithoutPrefix() {
        String answer = engine.answer("Kapan yoga dimulai?", knowledgeBase, List.of());

        assertThat(answer).contains("Yoga");
        assertThat(answer).doesNotStartWith("KELAS:");
    }

    @Test
    void answer_noKeywordMatch_returnsGymOnlyFallback() {
        assertThat(engine.answer("Berikan resep rendang", knowledgeBase, List.of()))
                .isEqualTo(RuleBasedAiEngine.FALLBACK_MESSAGE);
    }

    @Test
    void answer_nullQueryOrEmptyKnowledgeBase_returnsFallback() {
        assertThat(engine.answer(null, knowledgeBase, List.of()))
                .isEqualTo(RuleBasedAiEngine.FALLBACK_MESSAGE);
        assertThat(engine.answer("halo", List.of(), List.of()))
                .isEqualTo(RuleBasedAiEngine.FALLBACK_MESSAGE);
    }
}
