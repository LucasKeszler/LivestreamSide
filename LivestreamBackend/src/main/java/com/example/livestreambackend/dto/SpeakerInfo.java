package com.example.livestreambackend.dto;

/**
 * One speaker on the video details page: the name (a link to the speaker's profile) and the rest as text,
 * e.g. name "Anna Holm" and details "Klimaforsker, Københavns Universitet".
 */
public class SpeakerInfo {

    /**
     * For the link to the speaker's profile (/speakers/{id}).
     */
    private final Long id;
    private final String name;
    /**
     * Title and organisation separated by commas; empty if the speaker has neither.
     */
    private final String details;

    public SpeakerInfo(Long id, String name, String details) {
        this.id = id;
        this.name = name;
        this.details = details == null ? "" : details;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDetails() {
        return details;
    }

    /**
     * Name and details as one text, e.g. "Anna Holm, Klimaforsker, Københavns Universitet".
     */
    public String getText() {
        return details.isEmpty() ? name : name + ", " + details;
    }
}
