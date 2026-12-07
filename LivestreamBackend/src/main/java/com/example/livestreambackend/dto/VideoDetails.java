package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * What the video details page (/videos/{id}) shows about one video.
 * Built by VideoCatalogService, so the page never touches the Video entity directly.
 * <p>
 * Each entry in {@link #getSpeakers()} is one speaker: the name (shown as a link to the speaker's videos)
 * and the rest as text, e.g. "Anna Holm" + "Klimaforsker, Københavns Universitet".
 * The video file itself is deliberately not included: it is only given to customers
 * who have bought access (user story #13).
 */
public class VideoDetails {

    private final Long id;
    private final String title;
    private final String description;
    private final List<SpeakerInfo> speakers;
    private final Integer durationMinutes;
    private final BigDecimal price;
    private final boolean available;
    private final String eventTitle;
    private final Long eventId;
    private final BigDecimal yearPassPrice;
    private final boolean hidden;

    public VideoDetails(Long id, String title, String description, List<SpeakerInfo> speakers, Integer durationMinutes,
                        BigDecimal price, boolean available, String eventTitle, Long eventId, BigDecimal yearPassPrice,
                        boolean hidden) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.speakers = List.copyOf(speakers);
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.available = available;
        this.eventTitle = eventTitle;
        this.eventId = eventId;
        this.yearPassPrice = yearPassPrice;
        this.hidden = hidden;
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

    public List<SpeakerInfo> getSpeakers() {
        return speakers;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    /**
     * The event the video belongs to, used for the year pass checkout link.
     */
    public Long getEventId() {
        return eventId;
    }

    /**
     * Hidden by an admin (user story #18).
     */
    public boolean isHidden() {
        return hidden;
    }

    /**
     * A hidden video's page is only shown to users who already have access (they can still watch it).
     * Everybody else gets "not found", as if the video did not exist.
     */
    public boolean isVisibleTo(boolean userHasAccess) {
        return !hidden || userHasAccess;
    }

    /**
     * The price of the year pass for the video's event, so the page can offer it as an alternative.
     */
    public BigDecimal getYearPassPrice() {
        return yearPassPrice;
    }
}
