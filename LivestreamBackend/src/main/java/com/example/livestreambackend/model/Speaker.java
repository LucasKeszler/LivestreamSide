package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.Period;


@Entity
public class Speaker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique, so the admin cannot create the same person twice (checked ignoring case in SpeakerService).
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * The speaker's age is calculated from this, so it is always correct. Optional for older profiles.
     */
    private LocalDate birthDate;

    private String title;

    private String organization;

    @Column(length = 1000)
    private String bio;

    /**
     * Link to a picture of the speaker, shown in the search suggestions. Optional: null shows a default picture.
     */
    private String photoUrl;

    protected Speaker() {
    }

    public Speaker(String name) {
        this(name, null, null, null);
    }

    public Speaker(String name, String title, String organization, String bio) {
        this.name = name;
        this.organization = organization;
        this.title = title;
        this.bio = bio;
    }

    /**
     * A new speaker profile, created by the admin before the speaker is added to videos.
     */
    public Speaker(String name, LocalDate birthDate, String title, String organization, String bio, String photoUrl) {
        this(name, title, organization, bio);
        this.birthDate = birthDate;
        this.photoUrl = photoUrl;
    }

    /**
     * Corrects the profile (admin).
     */
    public void editDetails(String name, LocalDate birthDate, String title, String organization, String bio,
                            String photoUrl) {
        this.name = name;
        this.birthDate = birthDate;
        this.title = title;
        this.organization = organization;
        this.bio = bio;
        this.photoUrl = photoUrl;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    /**
     * The speaker's age in whole years on the given day, e.g. 21; null if the birth date is not known.
     * The day is a parameter (not "now"), so the result can be tested.
     */
    public Integer getAge(LocalDate today) {
        return birthDate == null ? null : Period.between(birthDate, today).getYears();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBio() {
        return bio;
    }

    public String getOrganization() {
        return organization;
    }

    public String getTitle() {
        return title;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    /**
     * Title and organisation as one text, e.g. "Klimaforsker, Københavns Universitet".
     * Missing or blank parts are left out, so there are no extra commas; "" if the speaker has neither.
     */
    public String getRoleText() {
        return java.util.stream.Stream.of(title, organization)
                .filter(text -> text != null && !text.isBlank())
                .collect(java.util.stream.Collectors.joining(", "));
    }
}
