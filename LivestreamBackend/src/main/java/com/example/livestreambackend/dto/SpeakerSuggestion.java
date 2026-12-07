package com.example.livestreambackend.dto;

/**
 * A speaker in the search suggestions under the header search field (like players in a sports site's search).
 * Only what the page needs: name, picture and how many visible videos the speaker is in.
 */
public class SpeakerSuggestion {

    /**
     * For the link to the speaker's profile (/speakers/{id}).
     */
    private final Long id;
    private final String name;
    /**
     * null means "no picture": the page then shows a default picture.
     */
    private final String photoUrl;
    private final int videoCount;

    public SpeakerSuggestion(Long id, String name, String photoUrl, int videoCount) {
        this.id = id;
        this.name = name;
        this.photoUrl = photoUrl;
        this.videoCount = videoCount;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public int getVideoCount() {
        return videoCount;
    }
}
