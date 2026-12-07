package com.example.livestreambackend.dto;

/**
 * A speaker profile that can be chosen in the video form's search field (admin),
 * e.g. "Anna Holm, 21" with "Klimaforsker, Københavns Universitet" under it.
 */
public class SpeakerOption {

    private final Long id;
    private final String name;
    /**
     * null if the birth date is not known.
     */
    private final Integer age;
    private final String role;

    public SpeakerOption(Long id, String name, Integer age, String role) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role == null ? "" : role;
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

    /**
     * Name and age, e.g. "Anna Holm, 21"; only the name if the age is not known.
     */
    public String getLabel() {
        return age == null ? name : name + ", " + age;
    }
}
