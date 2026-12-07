package com.example.livestreambackend.dto;

/**
 * One speaker in the admin list: name, age, title/organisation and how many videos (also hidden ones) they are in.
 */
public class AdminSpeakerRow {

    private final Long id;
    private final String name;
    /**
     * null if the birth date is not known.
     */
    private final Integer age;
    private final String role;
    private final int videoCount;

    public AdminSpeakerRow(Long id, String name, Integer age, String role, int videoCount) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role == null ? "" : role;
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

    public String getRole() {
        return role;
    }

    public int getVideoCount() {
        return videoCount;
    }
}
