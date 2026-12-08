package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * "Synes godt om" on a comment. One per account and comment; liking again removes it.
 */
@Entity
@Table(name = "comment_like",
        uniqueConstraints = @UniqueConstraint(name = "uk_comment_like", columnNames = {"comment_id", "account_id"}))
public class CommentLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private Comment comment;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected CommentLike() {
    }

    public CommentLike(Comment comment, Account account, LocalDateTime now) {
        this.comment = comment;
        this.account = account;
        this.createdAt = now;
    }

    public Long getId() {
        return id;
    }

    public Comment getComment() {
        return comment;
    }

    public Account getAccount() {
        return account;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
