package com.example.livestreambackend.dto;

/**
 * One speaker on the "Talere" page: picture, name, title/organisation and how many visible videos they are in.
 */
public class SpeakerListItem {

    private final Long id;
    private final String name;
    /**
     * True if the speaker's own account is linked to the profile: shown as a blue check mark.
     */
    private final boolean verified;
    /**
     * Title and organisation, e.g. "Klimaforsker, Københavns Universitet"; "" if the speaker has neither.
     */
    private final String role;
    /**
     * null means "no picture": the page then shows a default picture.
     */
    private final String photoUrl;
    private final int videoCount;

    public SpeakerListItem(Long id, String name, String role, String photoUrl, int videoCount, boolean verified) {
        this.id = id;
        this.name = name;
        this.role = role == null ? "" : role;
        this.photoUrl = photoUrl;
        this.videoCount = videoCount;
        this.verified = verified;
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

    public String getPhotoUrl() {
        return photoUrl;
    }

    public int getVideoCount() {
        return videoCount;
    }

    public boolean isVerified() {
        return verified;
    }
}
