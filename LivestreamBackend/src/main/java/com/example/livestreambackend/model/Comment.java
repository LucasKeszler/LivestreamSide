package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * A comment under a video, like on YouTube. Written by a user who has access to the video
 * (purchase, year pass, own talk or admin). The author and admins can delete it.
 * <p>
 * A reply has a {@link #parent}. Replies are one level deep like on YouTube: a reply to a reply
 * is put under the same top-level comment.
 */
@Entity
@Table(name = "video_comment", indexes = @Index(name = "idx_video_comment_video", columnList = "video_id"))
public class Comment {

    public static final int MAX_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id")
    private Video video;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    /**
     * The top-level comment this is a reply to; null for a top-level comment.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Comment parent;

    @Column(nullable = false, length = MAX_LENGTH)
    private String text;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Comment() {
    }

    /**
     * @throws IllegalArgumentException if the text is blank or longer than {@link #MAX_LENGTH}
     */
    public Comment(Video video, Account account, String text, LocalDateTime now) {
        String trimmed = text == null ? "" : text.strip();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Skriv en kommentar");
        }
        if (trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Kommentaren må højst være " + MAX_LENGTH + " tegn");
        }
        this.video = video;
        this.account = account;
        this.text = trimmed;
        this.createdAt = now;
    }

    /**
     * A reply to a comment, under the same video. A reply to a reply goes under the top-level comment.
     *
     * @throws IllegalArgumentException if the text is blank or longer than {@link #MAX_LENGTH}
     */
    public static Comment reply(Comment parent, Account account, String text, LocalDateTime now) {
        Comment reply = new Comment(parent.getVideo(), account, text, now);
        reply.parent = parent.isReply() ? parent.getParent() : parent;
        return reply;
    }

    public boolean isReply() {
        return parent != null;
    }

    public Comment getParent() {
        return parent;
    }

    /**
     * True if the account wrote this comment.
     */
    public boolean isWrittenBy(Account other) {
        return other != null && account != null && account.getId() != null && account.getId().equals(other.getId());
    }

    public Long getId() {
        return id;
    }

    public Video getVideo() {
        return video;
    }

    public Account getAccount() {
        return account;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
