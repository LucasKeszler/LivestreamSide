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

    /**
     * The heading on the front page with the place in it, e.g. "Folkemødet Allinge 2025".
     * Without a location the event's own title is used.
     */
    public String getHeading() {
        if (location == null || location.isBlank()) {
            return eventTitle;
        }
        return "Folkemødet " + location.trim() + " " + year;
    }

    public BigDecimal getYearPassPrice() {
        return yearPassPrice;
    }

    public List<CatalogVideo> getVideos() {
        return videos;
    }

    /**
     * The order on the front page: first the videos the user can watch (bought, year pass or admin),
     * then the locked ones, and last the videos that are "kommer snart" (nothing to watch yet).
     * The order inside each part is kept (newest upload first), so a bought video moves to the front
     * without shuffling the rest.
     */
    public List<CatalogVideo> watchableFirst(VideoAccess access) {
        return videos.stream()
                .sorted(Comparator.comparingInt((CatalogVideo video) -> displayRank(video, access)))
                .toList();
    }

    private int displayRank(CatalogVideo video, VideoAccess access) {
        if (!video.isAvailable()) {
            return 2;
        }
        return access.canWatch(video.getId(), eventId) ? 0 : 1;
    }
}
