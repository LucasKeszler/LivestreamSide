package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * A message to one user, shown under "Notifikationer" in the profile menu
 * (e.g. "Din talerprofil er godkendt"). Unread notifications give a red dot on the profile icon.
 */
@Entity
@Table(name = "notification", indexes = @Index(name = "idx_notification_account", columnList = "account_id"))
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    /**
     * Where the notification leads, e.g. "/my-talks". Optional.
     */
    private String link;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * When the user saw it; null while it is unread.
     */
    private LocalDateTime readAt;

    protected Notification() {
    }

    public Notification(Account account, String title, String message, String link, LocalDateTime now) {
        this.account = account;
        this.title = title;
        this.message = message;
        this.link = link;
        this.createdAt = now;
    }

    /**
     * Marks the notification as read. Reading it again keeps the first time.
     */
    public void markAsRead(LocalDateTime now) {
        if (readAt == null) {
            readAt = now;
        }
    }

    public boolean isRead() {
        return readAt != null;
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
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

    public LocalDateTime getReadAt() {
        return readAt;
    }
}
