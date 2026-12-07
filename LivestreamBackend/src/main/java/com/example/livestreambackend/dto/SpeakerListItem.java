package com.example.livestreambackend.dto;

/**
 * One speaker on the "Talere" page: picture, name, title/organisation and how many visible videos they are in.
 */
public class SpeakerListItem {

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
     * null means "no picture": the page then shows a default picture.
     */
    private final String photoUrl;
    private final int videoCount;

    public SpeakerListItem(Long id, String name, Integer age, String role, String photoUrl, int videoCount) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role == null ? "" : role;
        this.photoUrl = photoUrl;
        this.videoCount = videoCount;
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

    public String getPhotoUrl() {
        return photoUrl;
    }

    public int getVideoCount() {
        return videoCount;
    }
}
