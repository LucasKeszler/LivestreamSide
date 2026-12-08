package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * When the user clicked the link in the "Bekræft din e-mail" mail; null until then.
     * Only a verified account can be linked to a speaker profile.
     */
    private LocalDateTime emailVerifiedAt;

    /**
     * The speaker profile this account belongs to (the speaker's own account), or null.
     * Unique, so one profile can only be linked to one account.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "speaker_id", unique = true)
    private Speaker speaker;

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    protected Account() {
    }

    public Account(String email, String name, String passwordHash, Role role) {
        this.email = normalizeEmail(email);
        this.name = name;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    /**
     * Marks the e-mail as verified. Verifying again keeps the first time.
     */
    public void markEmailVerified(LocalDateTime now) {
        if (emailVerifiedAt == null) {
            emailVerifiedAt = now;
        }
    }

    public Speaker getSpeaker() {
        return speaker;
    }

    public boolean isSpeaker() {
        return speaker != null;
    }

    /**
     * True if the account is linked to a speaker profile: the e-mail matched the profile or an admin approved
     * the claim. Shown as a blue check mark ("Verificeret taler"), and ready for e.g. a forum later.
     */
    public boolean isVerifiedSpeaker() {
        return isSpeaker();
    }

    /**
     * Links the account to the speaker's profile, so the speaker can see "Mine foredrag".
     *
     * @throws IllegalStateException if the e-mail is not verified, or the account is already linked to a speaker
     */
    public void linkToSpeaker(Speaker speaker) {
        if (!isEmailVerified()) {
            throw new IllegalStateException("Only an account with a verified e-mail can be linked to a speaker");
        }
        if (this.speaker != null) {
            throw new IllegalStateException("The account is already linked to a speaker");
        }
        this.speaker = speaker;
    }

    /**
     * Removes the link to the speaker profile (admin).
     */
    public void unlinkSpeaker() {
        this.speaker = null;
    }
}
