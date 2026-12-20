package com.musclelab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

/**
 * Satu pesan dalam percakapan {@link AIChatbot} (AGENTS.md 6.3).
 * Hidup mengikuti chatbot pemiliknya (komposisi, cascade dari sisi {@code AIChatbot}).
 */
@Entity
@Table(name = "messages")
public class Message {

    /** senderId untuk pesan dari bot (deviasi #7). */
    public static final String BOT_SENDER_ID = "BOT";

    public static final int MAX_CONTENT_LENGTH = 1000;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Id
    @Column(name = "message_id")
    private String messageId;

    @Column(name = "sender_id", nullable = false)
    private String senderId;

    @Column(name = "content", nullable = false, length = MAX_CONTENT_LENGTH)
    private String content;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false)
    private MessageType messageType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chatbot_id", nullable = false)
    private AIChatbot chatbot;

    protected Message() {
        // untuk JPA
    }

    public Message(String senderId, String content, MessageType messageType) {
        this.messageId = UUID.randomUUID().toString();
        this.senderId = senderId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.messageType = messageType;
    }

    public static Message user(String memberId, String content) {
        return new Message(memberId, content, MessageType.USER);
    }

    public static Message bot(String content) {
        return new Message(BOT_SENDER_ID, content, MessageType.BOT);
    }

    /** Validasi isi: pengirim ada, konten tidak kosong dan tidak terlalu panjang, tipe valid. */
    public boolean validateMessage() {
        return senderId != null && !senderId.isBlank()
                && content != null && !content.isBlank()
                && content.trim().length() <= MAX_CONTENT_LENGTH
                && messageType != null
                && timestamp != null;
    }

    public String formatMessage() {
        String when = timestamp == null ? "-" : timestamp.format(FORMATTER);
        return when + " [" + senderId + "] " + content;
    }

    void setChatbot(AIChatbot chatbot) {
        this.chatbot = chatbot;
    }

    // Package-private untuk mapper/test JPA: hanya pemilik (AIChatbot) yang mengaitkan pesan.
    AIChatbot getChatbot() {
        return chatbot;
    }

    public String getMessageId() {
        return messageId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Message message)) {
            return false;
        }
        return messageId != null && messageId.equals(message.messageId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(messageId);
    }
}
