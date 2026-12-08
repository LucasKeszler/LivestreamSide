package com.example.livestreambackend.dto;

import java.util.List;

/**
 * One Folkemøde on a speaker's profile: the year, the event's title and the speaker's videos from that year.
 */
public class SpeakerYear {

    private final int year;
    private final String eventTitle;
    private final List<VideoSearchResult> videos;

    public SpeakerYear(int year, String eventTitle, List<VideoSearchResult> videos) {
        this.year = year;
        this.eventTitle = eventTitle;
        this.videos = List.copyOf(videos);
    }

    public int getYear() {
        return year;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public List<VideoSearchResult> getVideos() {
        return videos;
    }
}
