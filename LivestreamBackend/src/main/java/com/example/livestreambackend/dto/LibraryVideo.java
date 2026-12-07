package com.example.livestreambackend.dto;

import java.time.LocalDateTime;

/**
 * A video the customer can watch, shown under "Dine videoer" on "Mine køb".
 * Either bought on its own (purchasedAt is set) or included in a year pass (purchasedAt is null).
 */
public class LibraryVideo {

    private final Long videoId;
    private final String title;
    /**
     * null shows a placeholder.
     */
    private final String thumbnailUrl;
    /**
     * false = not uploaded yet ("kommer snart"), so the card links to the details page instead of the player.
     */
    private final boolean available;
    private final int eventYear;
    /**
     * When the video was bought on its own; null when the access comes from a year pass.
     */
    private final LocalDateTime purchasedAt;

    public LibraryVideo(Long videoId, String title, String thumbnailUrl, boolean available, int eventYear,
                        LocalDateTime purchasedAt) {
        this.videoId = videoId;
        this.title = title;
        this.thumbnailUrl = thumbnailUrl;
        this.available = available;
        this.eventYear = eventYear;
        this.purchasedAt = purchasedAt;
    }

    public Long getVideoId() {
        return videoId;
    }

    public String getTitle() {
        return title;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public boolean isAvailable() {
        return available;
    }

    public int getEventYear() {
        return eventYear;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }

    /**
     * True if the access comes from a year pass and not from buying the video on its own.
     */
    public boolean isViaYearPass() {
        return purchasedAt == null;
    }
}
