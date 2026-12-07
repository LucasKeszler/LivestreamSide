package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Én video i kataloget på forsiden, med det en gæst må se:
 * titel, talere, beskrivelse, varighed, pris og thumbnail (ikke selve videoen).
 * Siden får denne klasse i stedet for Video-entiteten, så den aldrig rører lazy JPA-felter.
 */
public class CatalogVideo {

    private final Long id;
    private final String title;
    private final String description;
    private final List<SpeakerRef> speakers;
    private final Integer durationMinutes;
    private final BigDecimal price;
    private final String thumbnailUrl;
    private final boolean available;

    /**
     * Shown after the speakers like on YouTube: "Talere: Anna Holm • 1,2 t. visninger • for 3 uger siden".
     */
    private final long viewCount;
    /**
     * null = not put online yet.
     */
    private final LocalDateTime publishedAt;

    public CatalogVideo(Long id, String title, String description, List<SpeakerRef> speakers,
                        Integer durationMinutes, BigDecimal price, String thumbnailUrl, boolean available,
                        long viewCount, LocalDateTime publishedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.speakers = speakers;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.thumbnailUrl = thumbnailUrl;
        this.available = available;
        this.viewCount = viewCount;
        this.publishedAt = publishedAt;
    }

    /**
     * Without views and upload time (0 views, not put online).
     */
    public CatalogVideo(Long id, String title, String description, List<SpeakerRef> speakers,
                        Integer durationMinutes, BigDecimal price, String thumbnailUrl, boolean available) {
        this(id, title, description, speakers, durationMinutes, price, thumbnailUrl, available, 0, null);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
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

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * The length shown in the corner of the thumbnail, like on YouTube, e.g. "45:00" or "1:30:00".
     */
    public String getDurationLabel() {
        return VideoDuration.label(durationMinutes);
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    /**
     * False, hvis videoen er oprettet, men endnu ikke uploadet til videotjenesten.
     */
    public boolean isAvailable() {
        return available;
    }

    public long getViewCount() {
        return viewCount;
    }

    /**
     * Shown after the speakers, like on YouTube, e.g. "1,2 t. visninger".
     */
    public String getViewCountLabel() {
        return ViewCount.label(viewCount);
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    /**
     * When the video was put online, e.g. "for 3 uger siden"; null while it is "kommer snart".
     */
    public String getPublishedLabel() {
        return TimeAgo.label(publishedAt, LocalDateTime.now());
    }
}
