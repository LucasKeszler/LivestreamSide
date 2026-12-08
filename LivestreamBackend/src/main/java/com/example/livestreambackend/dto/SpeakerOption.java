package com.example.livestreambackend.dto;

/**
 * A speaker profile that can be chosen in the video form's search field (admin),
 * e.g. "Anna Holm" with "Klimaforsker, Københavns Universitet" under it.
 */
public class SpeakerOption {

    private final Long id;
    private final String name;
    private final String role;

    public SpeakerOption(Long id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role == null ? "" : role;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    /**
     * The text shown in the search field and on the chosen chip: the name.
     */
    public String getLabel() {
        return name;
    }
}
