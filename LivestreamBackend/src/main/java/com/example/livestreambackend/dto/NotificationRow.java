package com.example.livestreambackend.dto;

import java.time.LocalDateTime;

/**
 * One notification on the "Notifikationer" page.
 */
public class NotificationRow {

    private final String title;
    private final String message;
    private final String link;
    private final LocalDateTime createdAt;
    private final boolean unread;
    private final String timeAgoLabel;

    public NotificationRow(String title, String message, String link, LocalDateTime createdAt, boolean unread,
                           LocalDateTime now) {
        this.title = title;
        this.message = message;
        this.link = link;
        this.createdAt = createdAt;
        this.unread = unread;
        this.timeAgoLabel = TimeAgo.label(createdAt, now);
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getLink() {
        return link;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * True if the user had not seen it before opening the page (shown highlighted).
     */
    public boolean isUnread() {
        return unread;
    }

    /**
     * E.g. "for 5 minutter siden".
     */
    public String getTimeAgoLabel() {
        return timeAgoLabel;
    }
}
