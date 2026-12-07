package com.example.livestreambackend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * A user's request to be linked to a speaker profile ("Er det dig? Gør krav på profilen"),
 * used when the admin does not know the speaker's e-mail. The admin approves or rejects it.
 * <pre>
 *            approve()
 * PENDING ──────────────▶ APPROVED
 *    └──── reject() ────▶ REJECTED
 * </pre>
 * The status only changes through these methods, never through a setter.
 */
@Entity
@Table(name = "speaker_claim")
public class SpeakerClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "speaker_id")
    private Speaker speaker;

    /**
     * What the user wrote to the admin, e.g. which talk and organisation. Optional.
     */
    @Column(length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpeakerClaimStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * When the admin approved or rejected the request; null while it is PENDING.
     */
    private LocalDateTime decidedAt;

    protected SpeakerClaim() {
    }

    public SpeakerClaim(Account account, Speaker speaker, String message, LocalDateTime now) {
        this.account = account;
        this.speaker = speaker;
        this.message = message;
        this.status = SpeakerClaimStatus.PENDING;
        this.createdAt = now;
    }

    /**
     * PENDING → APPROVED. Linking the account is done by the service.
     *
     * @throws IllegalStateException if the request is not PENDING
     */
    public void approve(LocalDateTime now) {
        requireStatus(SpeakerClaimStatus.PENDING);
        this.status = SpeakerClaimStatus.APPROVED;
        this.decidedAt = now;
    }

    /**
     * PENDING → REJECTED.
     *
     * @throws IllegalStateException if the request is not PENDING
     */
    public void reject(LocalDateTime now) {
        requireStatus(SpeakerClaimStatus.PENDING);
        this.status = SpeakerClaimStatus.REJECTED;
        this.decidedAt = now;
    }

    public boolean isPending() {
        return status == SpeakerClaimStatus.PENDING;
    }

    private void requireStatus(SpeakerClaimStatus expected) {
        if (status != expected) {
            throw new IllegalStateException("Speaker claim is " + status + ", expected " + expected);
        }
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public Speaker getSpeaker() {
        return speaker;
    }

    public String getMessage() {
        return message;
    }

    public SpeakerClaimStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
}
