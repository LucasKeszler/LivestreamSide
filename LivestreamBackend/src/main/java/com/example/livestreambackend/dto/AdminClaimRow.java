package com.example.livestreambackend.dto;

import java.time.LocalDateTime;

/**
 * One open "Gør krav på profilen" request on the admin page: who asks, for which profile, and their message.
 */
public class AdminClaimRow {

    private final Long id;
    private final String accountName;
    private final String accountEmail;
    private final Long speakerId;
    private final String speakerName;
    private final String speakerRole;
    private final String message;
    private final LocalDateTime createdAt;

    public AdminClaimRow(Long id, String accountName, String accountEmail, Long speakerId, String speakerName,
                         String speakerRole, String message, LocalDateTime createdAt) {
        this.id = id;
        this.accountName = accountName;
        this.accountEmail = accountEmail;
        this.speakerId = speakerId;
        this.speakerName = speakerName;
        this.speakerRole = speakerRole == null ? "" : speakerRole;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getAccountName() {
        return accountName;
    }

    public String getAccountEmail() {
        return accountEmail;
    }

    public Long getSpeakerId() {
        return speakerId;
    }

    public String getSpeakerName() {
        return speakerName;
    }

    public String getSpeakerRole() {
        return speakerRole;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
