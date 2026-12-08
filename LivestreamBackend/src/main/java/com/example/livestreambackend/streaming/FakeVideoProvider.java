package com.example.livestreambackend.streaming;

import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Test version of {@link VideoProvider}, used until a real hosting service
 * such as Bunny Stream or Mux is chosen.
 * <p>
 * It creates real signed, time-limited links, but they point to our own test player
 * ({@code /test-stream/...}, see TestStreamController) instead of a hosting service.
 * The test player checks the signature and the expiry time, just like the real service will.
 * <p>
 * When a hosting service is chosen, add a new implementation of {@link VideoProvider}
 * (for example BunnyVideoProvider) and remove this one. Nothing else has to change.
 */
@Component
public class FakeVideoProvider implements VideoProvider {

    private final PlaybackUrlSigner signer;

    public FakeVideoProvider(PlaybackUrlSigner signer) {
        this.signer = signer;
    }

    @Override
    public String createPlaybackUrl(String videoReference) {
        long expiresAt = signer.newExpiry();
        return UriComponentsBuilder.fromPath("/test-stream/{reference}")
                .queryParam("expires", expiresAt)
                .queryParam("token", signer.sign(videoReference, expiresAt))
                .buildAndExpand(videoReference)
                .encode()
                .toUriString();
    }
}
