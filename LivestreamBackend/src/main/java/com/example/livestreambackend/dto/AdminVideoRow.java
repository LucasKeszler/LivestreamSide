package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * One row in the admin list of videos.
 * The page gets this instead of the Video entity, so it never touches lazy JPA fields (the speakers).
 */
public class AdminVideoRow {

    private final Long id;
    private final String title;
    private final int year;
    private final String eventTitle;
    private final List<SpeakerRef> speakers;
    private final BigDecimal price;
    private final boolean available;
    private final boolean hidden;

    public AdminVideoRow(Long id, String title, int year, String eventTitle,
                         List<SpeakerRef> speakers, BigDecimal price, boolean available, boolean hidden) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.eventTitle = eventTitle;
        this.speakers = speakers;
        this.price = price;
        this.available = available;
        this.hidden = hidden;
    }

    public Long getId() {
        return id;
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
     * The speakers with id, so the names can link to their profiles.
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

    /**
     * False until the video file is uploaded to the video service (videoReference is null).
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Hidden from the catalogue and search (user story #18).
     */
    public boolean isHidden() {
        return hidden;
    }
}
