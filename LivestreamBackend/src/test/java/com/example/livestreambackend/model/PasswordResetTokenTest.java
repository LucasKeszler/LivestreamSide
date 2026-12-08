package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordResetTokenTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 12, 0);

    private final Account account = new Account("mads@example.com", "Mads", "hash", Role.USER);

    @Test
    void newToken_isUsableUntilItExpires() {
        PasswordResetToken token = new PasswordResetToken(account, "hash", NOW.plusMinutes(60));

        assertThat(token.isUsable(NOW)).isTrue();
        assertThat(token.isUsable(NOW.plusMinutes(60))).isFalse();
    }

    @Test
    void markAsUsed_canOnlyBeDoneOnce() {
        PasswordResetToken token = new PasswordResetToken(account, "hash", NOW.plusMinutes(60));

        token.markAsUsed(NOW);

        assertThat(token.isUsable(NOW)).isFalse();
        assertThatThrownBy(() -> token.markAsUsed(NOW)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void markAsUsed_expiredToken_isRejected() {
        PasswordResetToken token = new PasswordResetToken(account, "hash", NOW.minusMinutes(1));

        assertThatThrownBy(() -> token.markAsUsed(NOW)).isInstanceOf(IllegalStateException.class);
        assertThat(token.getUsedAt()).isNull();
    }
}
