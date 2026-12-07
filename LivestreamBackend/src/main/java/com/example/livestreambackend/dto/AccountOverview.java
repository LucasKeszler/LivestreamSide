package com.example.livestreambackend.dto;

/**
 * The "Min konto" page: name, e-mail, whether the e-mail is verified and the linked speaker profile (if any).
 */
public class AccountOverview {

    private final String name;
    private final String email;
    private final boolean emailVerified;
    private final boolean admin;
    private final Long speakerId;
    private final String speakerName;

    public AccountOverview(String name, String email, boolean emailVerified, boolean admin,
                           Long speakerId, String speakerName) {
        this.name = name;
        this.email = email;
        this.emailVerified = emailVerified;
        this.admin = admin;
        this.speakerId = speakerId;
        this.speakerName = speakerName;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public boolean isAdmin() {
        return admin;
    }

    public Long getSpeakerId() {
        return speakerId;
    }

    public String getSpeakerName() {
        return speakerName;
    }

    public boolean isSpeaker() {
        return speakerId != null;
    }
}
