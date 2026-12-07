package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * "Rapportér kommentar": a user tells the admin that a comment breaks the rules. One per account and comment.
 * The admin either deletes the comment or dismisses the reports (both remove the reports).
 */
@Entity
@Table(name = "comment_report",
        uniqueConstraints = @UniqueConstraint(name = "uk_comment_report", columnNames = {"comment_id", "account_id"}))
public class CommentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private Comment comment;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReportReason reason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected CommentReport() {
    }

    public CommentReport(Comment comment, Account account, ReportReason reason, LocalDateTime now) {
        if (reason == null) {
            throw new IllegalArgumentException("Vælg en grund");
        }
        this.comment = comment;
        this.account = account;
        this.reason = reason;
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

    public ReportReason getReason() {
        return reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
