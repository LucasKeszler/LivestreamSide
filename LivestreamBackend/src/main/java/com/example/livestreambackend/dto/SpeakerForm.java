package com.example.livestreambackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data from the "Opret taler" and "Rediger taler" forms in admin.
 */
public class SpeakerForm {

    @NotBlank(message = "Navn skal udfyldes")
    @Size(max = 255, message = "Navnet må højst være 255 tegn")
    private String name;

    @Size(max = 255, message = "Titlen må højst være 255 tegn")
    private String title;

    @Size(max = 255, message = "Organisationen må højst være 255 tegn")
    private String organization;

    @Size(max = 1000, message = "Beskrivelsen må højst være 1000 tegn")
    private String bio;

    @Size(max = 255, message = "Billedlinket må højst være 255 tegn")
    private String photoUrl;

    /**
     * The speaker's own e-mail (optional, never shown publicly). An account with this e-mail is linked to the profile.
     */
    @Email(message = "Skriv en gyldig e-mail")
    @Size(max = 255, message = "E-mailen må højst være 255 tegn")
    private String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
