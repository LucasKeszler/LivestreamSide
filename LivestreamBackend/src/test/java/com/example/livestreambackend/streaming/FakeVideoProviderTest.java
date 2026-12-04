package com.example.livestreambackend.streaming;

import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class FakeVideoProviderTest {

    private final PlaybackUrlSigner signer = new PlaybackUrlSigner("test-key", Duration.ofMinutes(120),
            Clock.fixed(Instant.parse("2026-07-01T12:00:00Z"), ZoneOffset.UTC));
    private final VideoProvider provider = new FakeVideoProvider(signer);

    @Test
    void playbackUrl_pointsToTestPlayerWithValidSignature() {
        UriComponents url = UriComponentsBuilder.fromUriString(provider.createPlaybackUrl("video-1")).build();

        assertThat(url.getPath()).isEqualTo("/test-stream/video-1");

        long expires = Long.parseLong(url.getQueryParams().getFirst("expires"));
        String token = url.getQueryParams().getFirst("token");
        assertThat(signer.isValid("video-1", expires, token)).isTrue();
    }
}
