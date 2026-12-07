package com.example.livestreambackend.dto;

import java.util.Set;

/**
 * Which videos the logged-in user may watch, so the catalog can show "Se video" instead of "Køb video"
 * on everything the user already has access to.
 * <p>
 * Built by {@code PurchaseService.getVideoAccess} from the same rule as {@code hasAccessToVideo}:
 * admins see everything, others need a PAID purchase of the video or a PAID year pass for its event.
 * It only decides which button is shown; the backend still checks access when the video is played or bought.
 */
public class VideoAccess {

    private static final VideoAccess NONE = new VideoAccess(false, Set.of(), Set.of());
    private static final VideoAccess ADMIN = new VideoAccess(true, Set.of(), Set.of());

    private final boolean admin;
    private final Set<Long> purchasedVideoIds;
    private final Set<Long> yearPassEventIds;

    public VideoAccess(boolean admin, Set<Long> purchasedVideoIds, Set<Long> yearPassEventIds) {
        this.admin = admin;
        this.purchasedVideoIds = Set.copyOf(purchasedVideoIds);
        this.yearPassEventIds = Set.copyOf(yearPassEventIds);
    }

    /**
     * For guests and users who have bought nothing.
     */
    public static VideoAccess none() {
        return NONE;
    }

    /**
     * Admins watch every video for free.
     */
    public static VideoAccess admin() {
        return ADMIN;
    }

    public boolean isAdmin() {
        return admin;
    }

    /**
     * True if the user may watch the video, which belongs to the given event.
     */
    public boolean canWatch(Long videoId, Long eventId) {
        return admin || purchasedVideoIds.contains(videoId) || yearPassEventIds.contains(eventId);
    }

    /**
     * True if the user has bought a year pass for the event (admins have none, they need none).
     */
    public boolean hasYearPass(Long eventId) {
        return yearPassEventIds.contains(eventId);
    }
}
