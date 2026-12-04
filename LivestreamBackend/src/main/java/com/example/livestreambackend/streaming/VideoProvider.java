package com.example.livestreambackend.streaming;

/**
 * Gives out playback links from the video hosting service (for example Bunny Stream or Mux).
 * <p>
 * The services only depend on this interface, not on a specific hosting service,
 * so the service can be chosen or replaced later without changing the rest of the code
 * (Strategy pattern / Dependency Inversion), just like {@code PaymentProvider}.
 * <p>
 * The caller must check access BEFORE asking for a link. A link is signed and expires,
 * so a customer cannot share it and give others lasting access.
 */
public interface VideoProvider {

    /**
     * Creates a signed, time-limited link that plays the video.
     *
     * @param videoReference the video's id at the hosting service ({@code Video.videoReference})
     * @return a URL that can be used as the source of the player (an iframe)
     */
    String createPlaybackUrl(String videoReference);
}
