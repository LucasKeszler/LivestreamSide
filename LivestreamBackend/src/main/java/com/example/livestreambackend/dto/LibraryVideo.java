package com.example.livestreambackend.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A video the customer can watch, shown under "Dine videoer" on "Mine køb".
 * Either bought on its own (purchasedAt is set) or included in a year pass (purchasedAt is null).
 */
public class LibraryVideo {

    private final Long videoId;
    private final String title;
    /**
     * Shown under the title like on the front page; each name links to the speaker's profile.
     */
    private final List<SpeakerRef> speakers;
    /**
     * null = no description.
     */
    private final String description;
    /**
     * null = unknown length.
     */
    private final Integer durationMinutes;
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

    public LibraryVideo(Long videoId, String title, List<SpeakerRef> speakers, String description,
                        Integer durationMinutes, String thumbnailUrl, boolean available, int eventYear,
                        LocalDateTime purchasedAt) {
        this.videoId = videoId;
        this.title = title;
        this.speakers = speakers;
        this.description = description;
        this.durationMinutes = durationMinutes;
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

    public List<SpeakerRef> getSpeakers() {
        return speakers;
    }

    public List<String> getSpeakerNames() {
        return speakers.stream().map(SpeakerRef::getName).toList();
    }

    public String getDescription() {
        return description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * The length shown in the corner of the thumbnail, like on YouTube, e.g. "45:00" or "1:30:00".
     */
    public String getDurationLabel() {
        return VideoDuration.label(durationMinutes);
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
