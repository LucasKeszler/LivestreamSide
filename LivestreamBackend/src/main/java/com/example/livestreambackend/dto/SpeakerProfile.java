package com.example.livestreambackend.dto;

import java.util.List;

/**
 * A speaker's profile page (/speakers/{id}): picture, name, title/organisation, bio and the visible videos
 * the speaker is in, grouped by Folkemøde (newest year first). Inspired by a player profile on a sports site.
 */
public class SpeakerProfile {

    private final Long id;
    private final String name;
    /**
     * null if the birth date is not known.
     */
    private final Integer age;
    /**
     * Title and organisation, e.g. "Klimaforsker, Københavns Universitet"; "" if the speaker has neither.
     */
    private final String role;
    /**
     * null if there is no bio.
     */
    private final String bio;
    /**
     * null means "no picture": the page then shows a default picture.
     */
    private final String photoUrl;
    private final List<SpeakerYear> years;

    public SpeakerProfile(Long id, String name, Integer age, String role, String bio, String photoUrl,
                          List<SpeakerYear> years) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role == null ? "" : role;
        this.bio = bio;
        this.photoUrl = photoUrl;
        this.years = List.copyOf(years);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }

    /**
     * Name and age, e.g. "Anna Holm, 21"; only the name if the age is not known.
     */
    public String getNameWithAge() {
        return age == null ? name : name + ", " + age;
    }

    public String getRole() {
        return role;
    }

    public String getBio() {
        return bio;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public List<SpeakerYear> getYears() {
        return years;
    }

    /**
     * How many visible videos the speaker is in, across all years.
     */
    public int getVideoCount() {
        return years.stream().mapToInt(year -> year.getVideos().size()).sum();
    }

    /**
     * The first year the speaker was at Folkemødet (with a visible video); null without videos.
     */
    public Integer getFirstYear() {
        return years.isEmpty() ? null : years.getLast().getYear();
    }

    /**
     * The newest year the speaker was at Folkemødet; null without videos.
     */
    public Integer getLatestYear() {
        return years.isEmpty() ? null : years.getFirst().getYear();
    }
}
