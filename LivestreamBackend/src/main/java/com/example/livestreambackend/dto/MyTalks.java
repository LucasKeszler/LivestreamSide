package com.example.livestreambackend.dto;

import java.util.List;

/**
 * The "Mine foredrag" page: the speaker profile linked to the logged-in account and the videos the speaker is in.
 * When the account is not linked to a speaker, {@link #isLinked()} is false and the page explains how to become linked.
 */
public class MyTalks {

    private final boolean linked;
    private final boolean emailVerified;
    private final Long speakerId;
    private final String speakerName;
    private final String role;
    private final String photoUrl;
    private final List<CatalogVideo> videos;

    private MyTalks(boolean linked, boolean emailVerified, Long speakerId, String speakerName, String role,
                    String photoUrl, List<CatalogVideo> videos) {
        this.linked = linked;
        this.emailVerified = emailVerified;
        this.speakerId = speakerId;
        this.speakerName = speakerName;
        this.role = role == null ? "" : role;
        this.photoUrl = photoUrl;
        this.videos = List.copyOf(videos);
    }

    /**
     * The account is linked to a speaker; the videos are newest first.
     */
    public static MyTalks of(Long speakerId, String speakerName, String role, String photoUrl, List<CatalogVideo> videos) {
        return new MyTalks(true, true, speakerId, speakerName, role, photoUrl, videos);
    }

    /**
     * The account is not linked to any speaker (yet).
     */
    public static MyTalks notLinked(boolean emailVerified) {
        return new MyTalks(false, emailVerified, null, null, null, null, List.of());
    }

    public boolean isLinked() {
        return linked;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public Long getSpeakerId() {
        return speakerId;
    }

    public String getSpeakerName() {
        return speakerName;
    }

    public String getRole() {
        return role;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public List<CatalogVideo> getVideos() {
        return videos;
    }

    /**
     * Views of all the speaker's videos together, e.g. "1,2 t. visninger".
     */
    public String getTotalViewsLabel() {
        return ViewCount.label(videos.stream().mapToLong(CatalogVideo::getViewCount).sum());
    }
}
