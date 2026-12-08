package com.example.livestreambackend.streaming;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

/**
 * Signs and checks playback links with HMAC-SHA256.
 * <p>
 * A link carries an expiry time and a token. The token is a signature of the video reference
 * and the expiry time, made with a secret key that only the server knows.
 * Changing the reference or moving the expiry time makes the token invalid,
 * so a link cannot be reused for another video or kept alive longer.
 * <p>
 * The key is read from the environment variable VIDEO_SIGNING_KEY. The fallback value
 * is only meant for local development and must never be used in production.
 */
@Component
public class PlaybackUrlSigner {

    private static final String ALGORITHM = "HmacSHA256";

    private final byte[] key;
    private final Duration validity;
    private final Clock clock;

    @Autowired
    public PlaybackUrlSigner(@Value("${VIDEO_SIGNING_KEY:local-development-key-not-secret}") String key,
                             @Value("${video.playback.url-validity-minutes:120}") long validityMinutes) {
        this(key, Duration.ofMinutes(validityMinutes), Clock.systemUTC());
    }

    /**
     * Lets tests control the time.
     */
    PlaybackUrlSigner(String key, Duration validity, Clock clock) {
        this.key = key.getBytes(StandardCharsets.UTF_8);
        this.validity = validity;
        this.clock = clock;
    }

    /**
     * The expiry time for a link created now, in seconds since 1970 (Unix time).
     */
    public long newExpiry() {
        return Instant.now(clock).plus(validity).getEpochSecond();
    }

    /**
     * The token for this video reference and expiry time.
     */
    public String sign(String videoReference, long expiresAt) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(key, ALGORITHM));
            byte[] signature = mac.doFinal((videoReference + "|" + expiresAt).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not sign playback link", e);
        }
    }

    /**
     * True if the token belongs to this reference and expiry time, and the link has not expired.
     */
    public boolean isValid(String videoReference, long expiresAt, String token) {
        if (token == null || Instant.now(clock).getEpochSecond() > expiresAt) {
            return false;
        }
        byte[] expected = sign(videoReference, expiresAt).getBytes(StandardCharsets.UTF_8);
        // Constant-time comparison, so the response time does not reveal how much of the token was right.
        return MessageDigest.isEqual(expected, token.getBytes(StandardCharsets.UTF_8));
    }
}
