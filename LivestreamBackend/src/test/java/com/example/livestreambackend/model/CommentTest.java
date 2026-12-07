package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommentTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 6, 12, 10, 0);

    private static Account account(Long id) {
        Account account = new Account("user" + id + "@example.com", "Bruger", "hash", Role.USER);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    @Test
    void textIsTrimmed_andKeepsLineBreaksInside() {
        Comment comment = new Comment(null, account(1L), "  Første linje\nAnden linje  ", NOW);

        assertThat(comment.getText()).isEqualTo("Første linje\nAnden linje");
        assertThat(comment.getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    void blankOrTooLongText_isRejected() {
        assertThatThrownBy(() -> new Comment(null, account(1L), "   ", NOW))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Skriv en kommentar");
        assertThatThrownBy(() -> new Comment(null, account(1L), null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Comment(null, account(1L), "a".repeat(Comment.MAX_LENGTH + 1), NOW))
                .isInstanceOf(IllegalArgumentException.class);
        // Exactly the maximum is fine
        assertThat(new Comment(null, account(1L), "a".repeat(Comment.MAX_LENGTH), NOW).getText())
                .hasSize(Comment.MAX_LENGTH);
    }

    @Test
    void isWrittenBy_comparesTheAccounts() {
        Comment comment = new Comment(null, account(1L), "Hej", NOW);

        assertThat(comment.isWrittenBy(account(1L))).isTrue();
        assertThat(comment.isWrittenBy(account(2L))).isFalse();
        assertThat(comment.isWrittenBy(null)).isFalse();
    }

    @Test
    void reply_isUnderTheSameVideo_andAReplyToAReplyGoesUnderTheTopLevelComment() {
        Video video = new Video("Klimadebat", null, 45, java.math.BigDecimal.TEN, null, null, "ref-1");
        Comment top = new Comment(video, account(1L), "Hvad synes I?", NOW);
        Comment reply = Comment.reply(top, account(2L), "Enig", NOW);
        Comment replyToReply = Comment.reply(reply, account(3L), "Også mig", NOW);

        assertThat(top.isReply()).isFalse();
        assertThat(reply.isReply()).isTrue();
        assertThat(reply.getParent()).isSameAs(top);
        assertThat(reply.getVideo()).isSameAs(video);
        assertThat(replyToReply.getParent()).isSameAs(top);
    }

    @Test
    void report_needsAReason() {
        Comment comment = new Comment(null, account(1L), "Hej", NOW);

        assertThatThrownBy(() -> new CommentReport(comment, account(2L), null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new CommentReport(comment, account(2L), ReportReason.SPAM, NOW).getReason())
                .isEqualTo(ReportReason.SPAM);
        assertThat(ReportReason.SPAM.getLabel()).isEqualTo("Spam eller reklame");
    }
}
