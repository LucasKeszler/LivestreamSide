package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * One video in the search results, with only what the page needs.
 * The page gets this instead of the Video entity, so it never touches lazy JPA fields.
 */
public class VideoSearchResult {

    private final Long id;
    /**
     * Needed to check a year pass, so the result can show a lock like on the front page.
     */
    private final Long eventId;
    private final String title;
    private final int year;
    private final String eventTitle;
    private final List<SpeakerRef> speakers;
    private final BigDecimal price;
    private final boolean available;
    /**
     * Picture shown to the right in the result; null shows a placeholder, like on the front page.
     */
    private final String thumbnailUrl;

    public VideoSearchResult(Long id, Long eventId, String title, int year, String eventTitle,
                             List<SpeakerRef> speakers, BigDecimal price, boolean available,
                             String thumbnailUrl) {
        this.id = id;
        this.eventId = eventId;
        this.title = title;
        this.year = year;
        this.eventTitle = eventTitle;
        this.speakers = speakers;
        this.price = price;
        this.available = available;
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public String getEventTitle() {
        return eventTitle;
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

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }
}
