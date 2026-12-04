package com.example.livestreambackend.streaming;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class PlaybackUrlSignerTest {

    private static final Instant NOW = Instant.parse("2026-07-01T12:00:00Z");

    private final PlaybackUrlSigner signer =
            new PlaybackUrlSigner("test-key", Duration.ofMinutes(120), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void newExpiry_isNowPlusValidity() {
        assertThat(signer.newExpiry()).isEqualTo(NOW.plus(Duration.ofMinutes(120)).getEpochSecond());
    }

    @Test
    void validToken_isAccepted() {
        long expires = signer.newExpiry();
        String token = signer.sign("video-1", expires);

        assertThat(signer.isValid("video-1", expires, token)).isTrue();
    }

    @Test
    void tokenForAnotherVideo_isRejected() {
        long expires = signer.newExpiry();
        String token = signer.sign("video-1", expires);

        assertThat(signer.isValid("video-2", expires, token)).isFalse();
    }

    @Test
    void movedExpiry_isRejected() {
        long expires = signer.newExpiry();
        String token = signer.sign("video-1", expires);

        // Trying to keep the link alive longer by changing "expires" in the URL
        assertThat(signer.isValid("video-1", expires + 3600, token)).isFalse();
    }

    @Test
    void expiredLink_isRejected() {
        long expired = NOW.minusSeconds(1).getEpochSecond();
        String token = signer.sign("video-1", expired);

        assertThat(signer.isValid("video-1", expired, token)).isFalse();
    }

    @Test
    void tokenFromAnotherKey_isRejected() {
        PlaybackUrlSigner otherServer =
                new PlaybackUrlSigner("other-key", Duration.ofMinutes(120), Clock.fixed(NOW, ZoneOffset.UTC));
        long expires = signer.newExpiry();

        assertThat(signer.isValid("video-1", expires, otherServer.sign("video-1", expires))).isFalse();
    }

    @Test
    void missingToken_isRejected() {
        assertThat(signer.isValid("video-1", signer.newExpiry(), null)).isFalse();
    }
}
