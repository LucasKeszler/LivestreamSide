package com.example.livestreambackend.dto;

/**
 * A speaker as a link: the id (for the profile page /speakers/{id}) and the name that is shown.
 * Used in the video lists (front page, search, "Mine køb") so every name can open the speaker's profile.
 */
public class SpeakerRef {

    private final Long id;
    private final String name;

    public SpeakerRef(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
