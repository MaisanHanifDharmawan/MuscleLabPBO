package com.musclelab.ai;

import com.musclelab.model.port.GymInfoProvider;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Pembangun knowledge base read-only (T4.2) dari {@link GymInfoProvider}:
 * kelas, jadwal, paket membership, dan fasilitas gym.
 * Data pribadi member tidak pernah dimasukkan ke knowledge base.
 */
@Component
public class KnowledgeBaseBuilder {

    public static final String PREFIX_SCHEDULE = "JADWAL:";
    public static final String PREFIX_MEMBERSHIP = "MEMBERSHIP:";
    public static final String PREFIX_CLASS = "KELAS:";
    public static final String PREFIX_FACILITY = "FASILITAS:";

    private final GymInfoProvider gymInfoProvider;

    public KnowledgeBaseBuilder(GymInfoProvider gymInfoProvider) {
        this.gymInfoProvider = gymInfoProvider;
    }

    public List<String> build() {
        List<String> knowledgeBase = new ArrayList<>();
        gymInfoProvider.scheduleInfo().forEach(e -> knowledgeBase.add(PREFIX_SCHEDULE + " " + e));
        gymInfoProvider.membershipPackages().forEach(e -> knowledgeBase.add(PREFIX_MEMBERSHIP + " " + e));
        gymInfoProvider.classes().forEach(e -> knowledgeBase.add(PREFIX_CLASS + " " + e));
        gymInfoProvider.facilities().forEach(e -> knowledgeBase.add(PREFIX_FACILITY + " " + e));
        return List.copyOf(knowledgeBase);
    }
}
