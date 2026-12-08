package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * A one-time link for resetting a forgotten password (issue #8).
 * <p>
 * Only a SHA-256 hash of the token is stored, so someone who reads the database cannot use the links.
 * A token can be used once and only until {@code expiresAt}.
 */
@Entity
@Table(name = "password_reset_token")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    /**
     * Null until the token is used (or replaced by a newer one).
     */
    private LocalDateTime usedAt;

    protected PasswordResetToken() {
    }

    public PasswordResetToken(Account account, String tokenHash, LocalDateTime expiresAt) {
        this.account = account;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    /**
     * True if the token has not been used and has not expired.
     */
    public boolean isUsable(LocalDateTime now) {
        return usedAt == null && now.isBefore(expiresAt);
    }

    /**
     * Uses up the token, so the link cannot be used again.
     *
     * @throws IllegalStateException if the token is already used or has expired
     */
    public void markAsUsed(LocalDateTime now) {
        if (!isUsable(now)) {
            throw new IllegalStateException("Password reset token is used or expired");
        }
        this.usedAt = now;
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }
}
