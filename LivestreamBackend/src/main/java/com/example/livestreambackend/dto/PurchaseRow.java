package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Én linje i tabellen over alle køb på "Mine køb".
 */
public class PurchaseRow {

    private final LocalDateTime purchasedAt;
    private final String typeLabel;
    private final String description;
    private final BigDecimal amount;
    private final Long videoId;
    private final Integer eventYear;
    /**
     * The video's picture (only for videos); null shows a placeholder.
     */
    private final String thumbnailUrl;
    /**
     * The video's speakers, sorted by name; empty for a year pass.
     */
    private final List<SpeakerRef> speakers;

    private PurchaseRow(LocalDateTime purchasedAt, String typeLabel, String description, BigDecimal amount,
                        Long videoId, Integer eventYear, String thumbnailUrl, List<SpeakerRef> speakers) {
        this.purchasedAt = purchasedAt;
        this.typeLabel = typeLabel;
        this.description = description;
        this.amount = amount;
        this.videoId = videoId;
        this.eventYear = eventYear;
        this.thumbnailUrl = thumbnailUrl;
        this.speakers = List.copyOf(speakers);
    }

    /**
     * A bought video. The row links to the video's player.
     */
    public static PurchaseRow ofVideo(LocalDateTime purchasedAt, String title, BigDecimal amount, Long videoId,
                                      String thumbnailUrl, List<SpeakerRef> speakers) {
        return new PurchaseRow(purchasedAt, "Video", title, amount, videoId, null, thumbnailUrl, speakers);
    }

    /**
     * A bought year pass. The row links to that year on the front page.
     */
    public static PurchaseRow ofYearPass(LocalDateTime purchasedAt, String eventTitle, BigDecimal amount, Integer eventYear) {
        return new PurchaseRow(purchasedAt, "Årspas", eventTitle, amount, null, eventYear, null, List.of());
    }

    /**
     * The speakers with id, so each name can link to the speaker's profile.
     */
    public List<SpeakerRef> getSpeakers() {
        return speakers;
    }

    public List<String> getSpeakerNames() {
        return speakers.stream().map(SpeakerRef::getName).toList();
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }

    /**
     * "Video" eller "Årspas".
     */
    public String getTypeLabel() {
        return typeLabel;
    }

    /**
     * Videoens titel eller eventets titel.
     */
    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Set for a video, otherwise null.
     */
    public Long getVideoId() {
        return videoId;
    }

    /**
     * Set for a year pass, otherwise null.
     */
    public Integer getEventYear() {
        return eventYear;
    }
}
