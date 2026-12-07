package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EmailVerificationTokenTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 7, 12, 0);

    private EmailVerificationToken newToken() {
        return new EmailVerificationToken(new Account("anna@example.com", "Anna", "hash", Role.USER),
                "a".repeat(64), NOW.plusHours(24));
    }

    @Test
    void usableUntilItExpires() {
        EmailVerificationToken token = newToken();

        assertThat(token.isUsable(NOW)).isTrue();
        assertThat(token.isUsable(NOW.plusHours(24).minusSeconds(1))).isTrue();
        assertThat(token.isUsable(NOW.plusHours(24).plusSeconds(1))).isFalse();
    }

    @Test
    void canOnlyBeUsedOnce() {
        EmailVerificationToken token = newToken();
        token.markAsUsed(NOW);

        assertThat(token.isUsable(NOW)).isFalse();
        assertThat(token.getUsedAt()).isEqualTo(NOW);
    }
}
