package com.example.livestreambackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Data from the "Opret taler" and "Rediger taler" forms in admin.
 */
public class SpeakerForm {

    @NotBlank(message = "Navn skal udfyldes")
    @Size(max = 255, message = "Navnet må højst være 255 tegn")
    private String name;

    /**
     * The age shown on the profile is calculated from this.
     */
    @NotNull(message = "Fødselsdato skal udfyldes")
    @Past(message = "Fødselsdatoen skal ligge før i dag")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @Size(max = 255, message = "Titlen må højst være 255 tegn")
    private String title;

    @Size(max = 255, message = "Organisationen må højst være 255 tegn")
    private String organization;

    @Size(max = 1000, message = "Beskrivelsen må højst være 1000 tegn")
    private String bio;

    @Size(max = 255, message = "Billedlinket må højst være 255 tegn")
    private String photoUrl;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
}
