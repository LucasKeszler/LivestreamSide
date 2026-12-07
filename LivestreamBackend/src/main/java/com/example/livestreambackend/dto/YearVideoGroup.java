package com.example.livestreambackend.dto;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Ét år (ét event) i kataloget med dets videoer.
 * Bruges til forsiden, hvor videoerne vises grupperet pr. år.
 */
public class YearVideoGroup {

    private final Long eventId;
    private final int year;
    private final String eventTitle;
    private final String location;
    private final BigDecimal yearPassPrice;
    private final List<CatalogVideo> videos;

    public YearVideoGroup(Long eventId, int year, String eventTitle, String location,
                          BigDecimal yearPassPrice, List<CatalogVideo> videos) {
        this.eventId = eventId;
        this.year = year;
        this.eventTitle = eventTitle;
        this.location = location;
        this.yearPassPrice = yearPassPrice;
        this.videos = videos;
    }

    /**
     * The event's id, used by the "Buy year pass" button.
     */
    public Long getEventId() {
        return eventId;
    }

    public int getYear() {
        return year;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getLocation() {
        return location;
    }

    public BigDecimal getYearPassPrice() {
        return yearPassPrice;
    }

    public List<CatalogVideo> getVideos() {
        return videos;
    }

    /**
     * The videos the user can watch (bought, year pass or admin) first, then the locked ones.
     * The order inside each part is kept, so a bought video moves to the front without shuffling the rest.
     */
    public List<CatalogVideo> watchableFirst(VideoAccess access) {
        return videos.stream()
                .sorted(Comparator.comparing((CatalogVideo video) -> !access.canWatch(video.getId(), eventId)))
                .toList();
    }
}
