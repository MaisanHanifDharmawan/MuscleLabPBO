package com.musclelab.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MessageTest {

    @Test
    void validateMessage_validUserAndBotMessages_returnTrue() {
        assertThat(Message.user("member-1", "Halo bot").validateMessage()).isTrue();
        assertThat(Message.bot("Halo member").validateMessage()).isTrue();
        assertThat(Message.bot("Halo").getSenderId()).isEqualTo(Message.BOT_SENDER_ID);
    }

    @Test
    void validateMessage_blankOrEmptyContent_returnsFalse() {
        assertThat(Message.user("member-1", "").validateMessage()).isFalse();
        assertThat(Message.user("member-1", "   ").validateMessage()).isFalse();
        assertThat(new Message("member-1", null, MessageType.USER).validateMessage()).isFalse();
    }

    @Test
    void validateMessage_blankSenderOrTooLongContent_returnsFalse() {
        assertThat(Message.user("", "halo").validateMessage()).isFalse();
        assertThat(Message.user("member-1", "a".repeat(1001)).validateMessage()).isFalse();
        assertThat(new Message("member-1", "halo", null).validateMessage()).isFalse();
    }

    @Test
    void formatMessage_containsSenderAndContent() {
        Message message = Message.user("member-1", "Jadwal kelas yoga kapan?");

        assertThat(message.formatMessage())
                .contains("[member-1]")
                .contains("Jadwal kelas yoga kapan?");
    }
}
