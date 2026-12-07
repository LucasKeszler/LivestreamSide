package com.example.livestreambackend.dto;

/**
 * One speaker in the admin list: name, title/organisation and how many videos (also hidden ones) they are in.
 */
public class AdminSpeakerRow {

    private final Long id;
    private final String name;
    private final String role;
    private final int videoCount;
    private final boolean hasEmail;
    private final String linkedAccountEmail;

    public AdminSpeakerRow(Long id, String name, String role, int videoCount) {
        this(id, name, role, videoCount, false, null);
    }

    /**
     * @param hasEmail           true if the admin has filled in the speaker's e-mail
     * @param linkedAccountEmail the e-mail of the speaker's own account, or null if no account is linked
     */
    public AdminSpeakerRow(Long id, String name, String role, int videoCount, boolean hasEmail, String linkedAccountEmail) {
        this.id = id;
        this.name = name;
        this.role = role == null ? "" : role;
        this.videoCount = videoCount;
        this.hasEmail = hasEmail;
        this.linkedAccountEmail = linkedAccountEmail;
    }

    public boolean isHasEmail() {
        return hasEmail;
    }

    public String getLinkedAccountEmail() {
        return linkedAccountEmail;
    }

    public boolean isLinked() {
        return linkedAccountEmail != null;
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

    public int getVideoCount() {
        return videoCount;
    }
}
