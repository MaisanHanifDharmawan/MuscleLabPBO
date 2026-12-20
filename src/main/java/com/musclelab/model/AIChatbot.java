package com.musclelab.model;

import com.musclelab.ai.AiEngine;
import com.musclelab.ai.KnowledgeBaseBuilder;
import com.musclelab.repository.AIChatbotRepository;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Sesi percakapan AI chatbot (AGENTS.md 6.2).
 *
 * <p>Relasi komposisi: {@code AIChatbot 1 -- 0..* Message} (cascade ALL +
 * orphanRemoval). Satu instance = satu sesi per pembukaan chat.
 *
 * <p>Guardrail (T4.4): chatbot hanya menjawab dari knowledge base read-only.
 * Permintaan yang mengubah data (booking/batal/ubah membership) ditolak
 * di {@link #processQuery(String)} sebelum diteruskan ke {@link AiEngine},
 * dan tidak ada method di class ini yang menyentuh booking/membership.
 * Input pengguna diperlakukan sebagai data tak tepercaya (tidak pernah
 * diteruskan sebagai instruksi).
 */
@Entity
@Table(name = "ai_chatbots")
public class AIChatbot {

    public static final String CHANGE_DATA_REFUSAL =
            "Maaf, saya tidak bisa mengubah booking, jadwal, atau membership. "
                    + "Silakan gunakan menu Booking untuk membuat atau mengubah sesi latihan Anda.";

    public static final String INVALID_MESSAGE_REPLY =
            "Pesan tidak valid: pesan kosong atau terlalu panjang. Silakan tulis pertanyaan yang singkat dan jelas.";

    private static final List<String> CHANGE_PHRASES = List.of(
            "batalkan booking", "cancel booking", "batal booking", "hapus booking",
            "ubah booking", "ganti booking", "pindahkan booking", "reschedule",
            "batalkan membership", "perpanjang membership", "ubah membership",
            "upgrade membership", "downgrade membership", "extend membership",
            "ubah jadwal", "ganti jadwal", "pindahkan jadwal",
            "buatkan booking", "booking untuk saya", "tolong bookingkan");

    private static final List<String> CHANGE_VERBS = List.of(
            "batalkan", "batal", "cancel", "ubah", "ganti", "pindah", "pindahkan",
            "hapus", "perpanjang", "upgrade", "downgrade", "tambah", "tambahkan");

    @Id
    @Column(name = "chatbot_id")
    private String chatbotId;

    @Column(name = "session_id", nullable = false, unique = true)
    private String sessionId;

    @Column(name = "member_id")
    private String memberId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "chatbot", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("timestamp ASC")
    private List<Message> conversationHistory = new ArrayList<>();

    /** Data read-only dari {@link KnowledgeBaseBuilder}; bukan kolom tabel. */
    @Transient
    private List<String> knowledgeBase = new ArrayList<>();

    @Transient
    private AiEngine aiEngine;

    @Transient
    private AIChatbotRepository repository;

    protected AIChatbot() {
        // untuk JPA
    }

    public AIChatbot(String sessionId, String memberId, List<String> knowledgeBase, AiEngine aiEngine) {
        this.chatbotId = UUID.randomUUID().toString();
        this.sessionId = sessionId;
        this.memberId = memberId;
        this.createdAt = LocalDateTime.now();
        if (knowledgeBase != null) {
            this.knowledgeBase = new ArrayList<>(knowledgeBase);
        }
        this.aiEngine = aiEngine;
    }

    /**
     * Memproses satu pertanyaan member (AGENTS.md 7.3): klasifikasi intent,
     * penolakan permintaan ubah-data, lalu jawaban dari knowledge base.
     * Pesan pengguna dan balasan bot disimpan sebagai {@link Message}.
     */
    public String processQuery(String query) {
        if (query == null || query.isBlank() || query.trim().length() > Message.MAX_CONTENT_LENGTH) {
            return INVALID_MESSAGE_REPLY;
        }
        String answer;
        if (isChangeDataRequest(query)) {
            answer = CHANGE_DATA_REFUSAL;
        } else if (isScheduleQuery(query)) {
            answer = provideScheduleInfo();
        } else if (isMembershipQuery(query)) {
            answer = provideMembershipInfo();
        } else if (isClassQuery(query)) {
            answer = provideClassInfo();
        } else if (isFacilityQuery(query)) {
            answer = provideFacilityInfo();
        } else {
            answer = handleFAQ(query);
        }
        addMessage(Message.user(memberId != null ? memberId : "member", query.trim()));
        addMessage(Message.bot(answer));
        return answer;
    }

    public String provideScheduleInfo() {
        return joinPrefixed(KnowledgeBaseBuilder.PREFIX_SCHEDULE,
                "Informasi jadwal belum tersedia saat ini.");
    }

    public String provideMembershipInfo() {
        return joinPrefixed(KnowledgeBaseBuilder.PREFIX_MEMBERSHIP,
                "Informasi paket membership belum tersedia saat ini.");
    }

    public String provideClassInfo() {
        return joinPrefixed(KnowledgeBaseBuilder.PREFIX_CLASS,
                "Informasi kelas/program latihan belum tersedia saat ini.");
    }

    public String provideFacilityInfo() {
        return joinPrefixed(KnowledgeBaseBuilder.PREFIX_FACILITY,
                "Informasi fasilitas belum tersedia saat ini.");
    }

    /** Jawaban umum/fasilitas lewat engine; fallback sopan bila engine tidak ada/tidak tahu. */
    public String handleFAQ(String question) {
        if (aiEngine == null) {
            return joinPrefixed(KnowledgeBaseBuilder.PREFIX_FACILITY,
                    "Maaf, saya hanya bisa membantu informasi fasilitas, program latihan, "
                            + "jadwal, dan paket membership MuscleLab.");
        }
        String answer = aiEngine.answer(question, knowledgeBase, getConversationHistory());
        return answer != null && !answer.isBlank()
                ? answer
                : "Maaf, saya hanya bisa membantu informasi fasilitas, program latihan, "
                        + "jadwal, dan paket membership MuscleLab.";
    }

    /** Mengaitkan repository untuk {@link #saveConversation()} (dipakai ChatbotService). */
    public void setRepository(AIChatbotRepository repository) {
        this.repository = repository;
    }

    /**
     * Mengikat ulang knowledge base, engine, dan repository pada instance yang
     * dimuat dari DB (field-field itu {@code @Transient}, sehingga hilang setelah
     * reload). Dipakai ChatbotService sebelum memproses pesan pada sesi lama.
     */
    public void attach(List<String> knowledgeBase, AiEngine aiEngine, AIChatbotRepository repository) {
        if (knowledgeBase != null) {
            this.knowledgeBase = new ArrayList<>(knowledgeBase);
        }
        this.aiEngine = aiEngine;
        this.repository = repository;
    }

    public void saveConversation() {
        if (repository == null) {
            throw new IllegalStateException("Repository belum terikat pada sesi chatbot ini");
        }
        repository.save(this);
    }

    public void saveConversation(AIChatbotRepository repository) {
        repository.save(this);
    }

    /** Deteksi intent ubah-data (lapis pertama guardrail, sebelum engine). */
    public static boolean isChangeDataRequest(String query) {
        if (query == null) {
            return false;
        }
        String q = query.toLowerCase();
        if (CHANGE_PHRASES.stream().anyMatch(q::contains)) {
            return true;
        }
        boolean mentionsMutableObject = q.contains("booking") || q.contains("membership")
                || q.contains("jadwal saya") || q.contains("sesi saya");
        boolean containsChangeVerb = CHANGE_VERBS.stream().anyMatch(q::contains);
        return mentionsMutableObject && containsChangeVerb;
    }

    private boolean isScheduleQuery(String query) {
        String q = query.toLowerCase();
        return q.contains("jadwal") || q.contains("jam buka") || q.contains("buka jam")
                || q.contains("tutup jam") || q.contains("kapan") && q.contains("buka");
    }

    private boolean isMembershipQuery(String query) {
        String q = query.toLowerCase();
        return q.contains("membership") || q.contains("paket") || q.contains("harga") || q.contains("biaya");
    }

    private boolean isClassQuery(String query) {
        String q = query.toLowerCase();
        return q.contains("kelas") || q.contains("program") || q.contains("latihan");
    }

    private boolean isFacilityQuery(String query) {
        String q = query.toLowerCase();
        return q.contains("fasilitas") || q.contains("sarana") || q.contains("prasarana");
    }

    private String joinPrefixed(String prefix, String fallback) {
        List<String> lines = knowledgeBase.stream()
                .filter(entry -> entry.startsWith(prefix))
                .map(entry -> entry.substring(prefix.length()).trim())
                .toList();
        return lines.isEmpty() ? fallback : String.join("\n", lines);
    }

    private void addMessage(Message message) {
        message.setChatbot(this);
        conversationHistory.add(message);
    }

    public String getChatbotId() {
        return chatbotId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Message> getConversationHistory() {
        return List.copyOf(conversationHistory);
    }

    public List<String> getKnowledgeBase() {
        return List.copyOf(knowledgeBase);
    }
}
