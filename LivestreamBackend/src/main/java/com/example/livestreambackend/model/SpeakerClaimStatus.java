package com.example.livestreambackend.model;

/**
 * The state of a "Gør krav på profilen" request. Starts as PENDING; the admin approves or rejects it.
 */
public enum SpeakerClaimStatus {
    PENDING,
    APPROVED,
    REJECTED
}
