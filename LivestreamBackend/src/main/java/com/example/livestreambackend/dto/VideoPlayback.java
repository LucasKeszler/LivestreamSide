package com.example.livestreambackend.dto;

/**
 * What the playback page shows for one video and the logged-in customer.
 * The playback URL is only set when the customer has access and the video has been uploaded.
 */
public class VideoPlayback {

    /**
     * How the customer has access to the video.
     */
    public enum AccessType {
        NONE,
        SINGLE_VIDEO,
        YEAR_PASS,
        /**
         * Admins watch all videos for free.
         */
        ADMIN
    }

    private final Long videoId;
    private final String title;
    private final Long eventId;
    private final int year;
    private final String eventTitle;
    private final AccessType accessType;
    private final boolean available;
    private final String playbackUrl;

    public VideoPlayback(Long videoId, String title, Long eventId, int year, String eventTitle,
                         AccessType accessType, boolean available, String playbackUrl) {
        this.videoId = videoId;
        this.title = title;
        this.eventId = eventId;
        this.year = year;
        this.eventTitle = eventTitle;
        this.accessType = accessType;
        this.available = available;
        this.playbackUrl = playbackUrl;
    }

    public Long getVideoId() {
        return videoId;
    }

    public String getTitle() {
        return title;
    }

    public Long getEventId() {
        return eventId;
    }

    public int getYear() {
        return year;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public AccessType getAccessType() {
        return accessType;
    }

    public boolean isHasAccess() {
        return accessType != AccessType.NONE;
    }

    /**
     * False if the video file has not been uploaded to the hosting service yet.
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Signed, time-limited link for the player, or null when the player must not be shown.
     */
    public String getPlaybackUrl() {
        return playbackUrl;
    }
}
